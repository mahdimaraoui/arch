package tn.unishop.microservice.commande.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Client REST vers le service produit (@Value("${produit.url}") + SimpleClientHttpRequestFactory). */
@Configuration
public class ClientConfig {

    @Bean(name = "produitClient")
    public RestClient produitClient(@Value("${produit.url}") String url) {
        SimpleClientHttpRequestFactory fabrique = new SimpleClientHttpRequestFactory();
        fabrique.setConnectTimeout(1000);
        fabrique.setReadTimeout(2000);
        return RestClient.builder().baseUrl(url).requestFactory(fabrique).build();
    }
}
