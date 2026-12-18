package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaiementPayPal implements ModePaiement {

    private static final Logger log = LoggerFactory.getLogger(PaiementPayPal.class);

    @Override
    public String code() {
        return "PAYPAL";
    }

    @Override
    public void payer(BigDecimal montant) {
        log.info("Paiement par PayPal : redirection vers PayPal...");
        log.info("Paiement PayPal validé pour {} TND", montant);
    }
}
