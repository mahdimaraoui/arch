package tn.unishop.soa.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.unishop.soa.model.LigneRequest;
import tn.unishop.soa.service.UnishopClientService;

import java.util.List;

/**
 * Service task BPMN : cree la commande avec ses lignes via l'API REST UniShop.
 * Lit {clientId, modePaiement, produitId, quantite} et stocke {commandeId}.
 */
@Component("creerCommandeDelegate")
public class CreerCommandeDelegate implements JavaDelegate {

    @Autowired
    private UnishopClientService unishop;

    @Override
    public void execute(DelegateExecution execution) {
        Long clientId = toLong(execution.getVariable("clientId"));
        String modePaiement = (String) execution.getVariable("modePaiement");
        Long produitId = toLong(execution.getVariable("produitId"));
        Integer quantite = toInt(execution.getVariable("quantite"));

        List<LigneRequest> lignes = List.of(new LigneRequest(produitId, quantite));
        Long commandeId = unishop.creerCommande(clientId, modePaiement, lignes);
        execution.setVariable("commandeId", commandeId);

        System.out.println("[BPMN] CreerCommandeDelegate -> commande creee, id=" + commandeId);
    }

    private static Long toLong(Object value) {
        return Long.parseLong(String.valueOf(value));
    }

    private static Integer toInt(Object value) {
        return Integer.parseInt(String.valueOf(value));
    }
}
