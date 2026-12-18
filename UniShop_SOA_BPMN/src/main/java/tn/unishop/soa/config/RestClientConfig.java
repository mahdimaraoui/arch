package tn.unishop.soa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configuration du client REST vers l'API UniShop (Evaluation 2, port 8083).
 * <p>
 * L'URL de base provient de {@code unishop.url} (variable d'environnement
 * {@code UNISHOP_URL}, valeur par {@code http://127.0.0.1:8083}). Aucun secret
 * n'est code en dur.
 */
@Configuration
public class RestClientConfig {

    @Bean(name = "unishopRestClient")
    public RestClient unishopRestClient(@Value("${unishop.url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new SimpleClientHttpRequestFactory())
                .build();
    }
}
