package tn.unishop.soa.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.unishop.soa.service.UnishopClientService;

import java.util.List;

/**
 * Service task BPMN : cree le client cible via l'API REST UniShop.
 * Lit les variables {clientNom, clientEmail} et stocke {clientId}.
 */
@Component("creerClientDelegate")
public class CreerClientDelegate implements JavaDelegate {

    @Autowired
    private UnishopClientService unishop;

    @Override
    public void execute(DelegateExecution execution) {
        String nom = (String) execution.getVariable("clientNom");
        String email = (String) execution.getVariable("clientEmail");

        Long clientId = unishop.creerClient(nom, email);
        execution.setVariable("clientId", clientId);

        System.out.println("[BPMN] CreerClientDelegate -> client cree, id=" + clientId);
    }
}
