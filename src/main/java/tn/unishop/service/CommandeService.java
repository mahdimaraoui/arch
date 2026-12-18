package tn.unishop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.dto.CommandeRequestDTO;
import tn.unishop.dto.CommandeResponseDTO;
import tn.unishop.dto.LigneCommandeRequestDTO;
import tn.unishop.exception.BusinessException;
import tn.unishop.exception.RequeteInvalideException;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.mapper.CommandeMapper;
import tn.unishop.model.Client;
import tn.unishop.model.Commande;
import tn.unishop.model.LigneCommande;
import tn.unishop.model.Produit;
import tn.unishop.model.StatutCommande;
import tn.unishop.repository.ClientRepository;
import tn.unishop.repository.CommandeRepository;
import tn.unishop.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Orchestrateur du processus de commande.
 *
 * Il ne contient aucune regle de calcul, de paiement, de persistance ou de
 * presentation : il enchaine les collaborateurs specialises
 * (calcul -> paiement -> enregistrement -> facture -> notification -> journal).
 */
@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final CalculateurPrix calculateurPrix;
    private final CommandeMapper mapper;
    private final FactureService factureService;
    private final NotificationService notificationService;
    private final JournalService journalService;
    private final Map<String, ModePaiement> modesPaiement;

    public CommandeService(CommandeRepository commandeRepository,
                           ClientRepository clientRepository,
                           ProduitRepository produitRepository,
                           CalculateurPrix calculateurPrix,
                           CommandeMapper mapper,
                           FactureService factureService,
                           NotificationService notificationService,
                           JournalService journalService,
                           List<ModePaiement> modesPaiement) {
        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
        this.calculateurPrix = calculateurPrix;
        this.mapper = mapper;
        this.factureService = factureService;
        this.notificationService = notificationService;
        this.journalService = journalService;

        Map<String, ModePaiement> parCode = new TreeMap<>();
        for (ModePaiement mode : modesPaiement) {
            parCode.put(mode.code().toUpperCase(Locale.ROOT), mode);
        }
        this.modesPaiement = Collections.unmodifiableMap(parCode);
    }

    @Transactional(readOnly = true)
    public List<CommandeResponseDTO> findAll() {
        return commandeRepository.findAll().stream()
                .map(this::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommandeResponseDTO findById(Long id) {
        return versResponse(getCommande(id));
    }

    /** Passage de commande pour un client existant (API REST). */
    @Transactional
    public CommandeResponseDTO create(CommandeRequestDTO dto) {
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec l'id " + dto.clientId()));
        return enregistrer(client, dto.modePaiement(), dto.lignes());
    }

    /**
     * Passage de commande depuis le formulaire Web : le client est cree dans la
     * meme transaction que la commande (annulation totale en cas d'echec).
     */
    @Transactional
    public CommandeResponseDTO createPourNouveauClient(String nom, String email, String modePaiement,
                                                       List<LigneCommandeRequestDTO> lignes) {
        Client nouveauClient = new Client(0, nom.trim(), email.trim());
        long clientId = clientRepository.insert(nouveauClient);
        nouveauClient.setId((int) clientId);
        return enregistrer(nouveauClient, modePaiement, lignes);
    }

    @Transactional
    public CommandeResponseDTO changerStatut(Long id, StatutCommande statut) {
        if (statut == null) {
            throw new RequeteInvalideException("Le statut est obligatoire.");
        }
        Commande commande = getCommande(id);
        commandeRepository.updateStatut(id, statut);
        commande.setStatut(statut);
        return versResponse(commande);
    }

    /**
     * Sequence d'orchestration commune. Doit etre appelee dans une transaction
     * ouverte par l'une des methodes publiques @Transactional.
     */
    private CommandeResponseDTO enregistrer(Client client, String modePaiement,
                                            List<LigneCommandeRequestDTO> lignesDto) {
        if (lignesDto == null || lignesDto.isEmpty()) {
            throw new RequeteInvalideException("La commande doit contenir au moins une ligne.");
        }

        // 1. Verification des produits (verrouillage pessimiste) et preparation des lignes
        List<LigneCommande> lignes = new ArrayList<>();
        Set<Long> produitsVus = new HashSet<>();
        for (LigneCommandeRequestDTO ligneDto : lignesDto) {
            if (ligneDto.produitId() == null || ligneDto.quantite() == null || ligneDto.quantite() <= 0) {
                throw new RequeteInvalideException(
                        "Chaque ligne doit préciser un produit et une quantité strictement positive.");
            }
            if (!produitsVus.add(ligneDto.produitId())) {
                throw new RequeteInvalideException(
                        "Un produit ne peut apparaître qu'une seule fois dans la commande.");
            }

            Produit produit = produitRepository.findByIdForUpdate(ligneDto.produitId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Produit introuvable avec l'id " + ligneDto.produitId()));

            if (produit.getStock() < ligneDto.quantite()) {
                throw new StockInsuffisantException(
                        "Stock insuffisant pour le produit " + produit.getNom()
                                + " : stock disponible = " + produit.getStock()
                                + ", quantité demandée = " + ligneDto.quantite());
            }

            LigneCommande ligne = new LigneCommande();
            ligne.setProduitId(produit.getId());
            ligne.setProduitNom(produit.getNom());
            ligne.setQuantite(ligneDto.quantite());
            ligne.setPrixUnitaire(produit.getPrix());
            lignes.add(ligne);
        }

        // 2. Calcul du total (delegue a CalculateurPrix)
        TotalCommande total = calculateurPrix.calculerTotal(lignes);

        // 3. Paiement (delegue au mode choisi par polymorphisme)
        String codePaiement = modePaiement == null ? "" : modePaiement.trim().toUpperCase(Locale.ROOT);
        ModePaiement paiement = modesPaiement.get(codePaiement);
        if (paiement == null) {
            throw new RequeteInvalideException(
                    "Mode de paiement inconnu : " + modePaiement
                            + " (valeurs acceptées : " + String.join(", ", modesPaiement.keySet()) + ")");
        }
        paiement.payer(total.montantTotal());

        // 4. Enregistrement de la commande, de ses lignes et decrement du stock
        long commandeId = commandeRepository.insert(client.getId(), StatutCommande.EN_ATTENTE, total.montantTotal());
        for (LigneCommande ligne : lignes) {
            commandeRepository.insertLigne(commandeId, ligne.getProduitId(),
                    ligne.getQuantite(), ligne.getPrixUnitaire());
            int misAJour = produitRepository.decrementerStock(ligne.getProduitId(), ligne.getQuantite());
            if (misAJour != 1) {
                throw new StockInsuffisantException(
                        "Le stock du produit " + ligne.getProduitNom()
                                + " a changé. Veuillez réessayer.");
            }
        }

        Commande commande = getCommande(commandeId);

        // 5. Facture, notification et journal (collaborateurs dedies)
        factureService.genererEtAfficher(commandeId, client, lignes, total);
        notificationService.envoyerConfirmation(client, commandeId, total.montantTotal());
        journalService.journaliser(client, lignes, codePaiement, total.montantTotal());

        return mapper.toResponse(commande, client, lignes);
    }

    private Commande getCommande(long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Commande introuvable avec l'id " + id));
    }

    private CommandeResponseDTO versResponse(Commande commande) {
        Client client = clientRepository.findById(commande.getClientId()).orElse(null);
        List<LigneCommande> lignes = commandeRepository.findLignesByCommandeId(commande.getId());
        return mapper.toResponse(commande, client, lignes);
    }
}
