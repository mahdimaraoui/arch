package tn.unishop.soa.controller;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controleur de pilotage du moteur BPMN (Evaluation 3).
 * Permet de demarrer une instance du processus de commande et de lister les
 * instances en cours, pour prouver l'orchestration reelle des services UniShop.
 */
@RestController
@RequestMapping("/api/processus")
public class ProcessController {

    private final RuntimeService runtimeService;

    public ProcessController(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    /** Demarre une instance du processus avec les variables passees en corps. */
    @PostMapping("/demarrer")
    public ResponseEntity<Map<String, Object>> demarrer(@RequestBody Map<String, Object> variables) {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                "processusCommandeUniShop", variables);
        Map<String, Object> reponse = new HashMap<>();
        reponse.put("processInstanceId", instance.getId());
        reponse.put("processDefinitionKey", instance.getProcessDefinitionKey());
        reponse.put("activite", instance.getActivityId());
        reponse.put("variables", variables);
        return ResponseEntity.ok(reponse);
    }

    /** Liste les instances de processus en cours. */
    @GetMapping("/instances")
    public ResponseEntity<List<Map<String, Object>>> instances() {
        List<Map<String, Object>> liste = runtimeService.createProcessInstanceQuery()
                .list()
                .stream()
                .map(pi -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("processInstanceId", pi.getId());
                    m.put("processDefinitionKey", pi.getProcessDefinitionKey());
                    m.put("activite", pi.getActivityId());
                    m.put("etat", pi.isEnded() ? "termine" : "encours");
                    return m;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(liste);
    }

    /** Point d' entree sante. */
    @GetMapping("/sante")
    public ResponseEntity<String> sante() {
        return ResponseEntity.ok("OK");
    }
}
