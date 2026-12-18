package tn.unishop.soa;

/**
 * Point de demarrage du moteur BPMN UniShop SOA (Evaluation 3).
 * <p>
 * Emballe le moteur Flowable (process engine + REST API expose sur le port 8085)
 * et orchestre des appels vers l'API REST UniShop (Evaluation 2, port 8083)
 * via des service tasks BPMN.
 */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UnishopSoaApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnishopSoaApplication.class, args);
    }
}
