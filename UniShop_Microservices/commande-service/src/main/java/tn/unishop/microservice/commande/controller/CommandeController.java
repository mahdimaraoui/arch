package tn.unishop.microservice.commande.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.unishop.microservice.commande.dto.CommandeRequestDTO;
import tn.unishop.microservice.commande.dto.CommandeResponseDTO;
import tn.unishop.microservice.commande.service.CommandeService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @GetMapping
    public List<CommandeResponseDTO> lister() {
        return commandeService.lister();
    }

    @GetMapping("/{id}")
    public CommandeResponseDTO trouver(@PathVariable Long id) {
        return commandeService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<CommandeResponseDTO> creer(@Valid @RequestBody CommandeRequestDTO dto) {
        CommandeResponseDTO created = commandeService.creer(
                dto.clientId(), dto.clientNom(), dto.clientEmail(),
                dto.modePaiement(), dto.lignes());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }
}
