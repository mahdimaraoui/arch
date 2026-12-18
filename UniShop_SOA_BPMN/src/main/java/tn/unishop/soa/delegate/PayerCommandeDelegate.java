package tn.unishop.soa.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.unishop.soa.service.UnishopClientService;

/**
 * Service task BPMN : confirme le paiement en mettant a jour le statut via
 * l'API REST UniShop (PATCH /api/commandes/{id}/statut).
 * Lit {commandeId, statut}.
 */
@Component("payerCommandeDelegate")
public class PayerCommandeDelegate implements JavaDelegate {

    @Autowired
    private UnishopClientService unishop;

    @Override
    public void execute(DelegateExecution execution) {
        Long commandeId = toLong(execution.getVariable("commandeId"));
        String statut = (String) execution.getVariable("statut");

        unishop.changerStatut(commandeId, statut);

        System.out.println("[BPMN] PayerCommandeDelegate -> commande " + commandeId + " passee en statut " + statut);
    }

    private static Long toLong(Object value) {
        return Long.parseLong(String.valueOf(value));
    }
}
