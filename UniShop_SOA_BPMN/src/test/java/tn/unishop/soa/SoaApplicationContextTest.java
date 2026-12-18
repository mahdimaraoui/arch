package tn.unishop.soa;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifie que le contexte Spring demarre et que le processus BPMN
 * "processusCommandeUniShop" est correctement deploye par Flowable.
 */
@SpringBootTest
class SoaApplicationContextTest {

    @Autowired
    private RepositoryService repositoryService;

    @Test
    void processusCommandeEstDeploie() {
        ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey("processusCommandeUniShop")
                .singleResult();
        assertThat(pd).isNotNull();
        assertThat(pd.getName()).isEqualTo("Processus de commande UniShop");
    }
}
