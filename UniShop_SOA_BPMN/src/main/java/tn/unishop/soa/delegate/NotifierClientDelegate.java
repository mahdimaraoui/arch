package tn.unishop.soa.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Service task BPMN : notifie le client (trace console ; a conecter a un service
 * de notification reele si disponible).
 * Lit {clientEmail, commandeId, statut}.
 */
@Component("notifierClientDelegate")
public class NotifierClientDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String email = (String) execution.getVariable("clientEmail");
        Long commandeId = (Long) execution.getVariable("commandeId");
        String statut = (String) execution.getVariable("statut");

        System.out.println("[BPMN] NotifierClientDelegate -> notification envoyee a "
                + email + " pour la commande " + commandeId + " (statut " + statut + ").");
    }
}
