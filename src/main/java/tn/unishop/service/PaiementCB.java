package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaiementCB implements ModePaiement {

    private static final Logger log = LoggerFactory.getLogger(PaiementCB.class);

    @Override
    public String code() {
        return "CB";
    }

    @Override
    public void payer(BigDecimal montant) {
        log.info("Paiement par carte bancaire : vérification du numéro...");
        log.info("Paiement CB validé pour {} TND", montant);
    }
}
