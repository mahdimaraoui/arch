package tn.unishop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Point d'entree de l'application UniShop refactorisee.
 *
 * L'application est conditionnee en WAR executable :
 * - java -jar target/UniShop.war --server.port=8083 (Tomcat embarque)
 * - ou deploiement du WAR dans un conteneur Servlet externe (Tomcat 11).
 */
@SpringBootApplication
public class UniShopApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(UniShopApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(UniShopApplication.class, args);
    }
}
