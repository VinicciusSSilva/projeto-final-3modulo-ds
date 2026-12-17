package br.com.estoque;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.test.context.SpringBootTest;

// Teste de integração: sobe a aplicação inteira e conecta no MySQL de verdade.
// Por isso NÃO roda no "mvnw test" comum (que roda só os testes unitários, sem banco).
// Para rodar: MySQL ligado + script database/estoque_db.sql executado + DB_PASSWORD definida e
//   ./mvnw test -Dteste.integracao=true
@SpringBootTest
@EnabledIfSystemProperty(named = "teste.integracao", matches = "true")
class EstoqueApplicationTests {

    @Test
    void contextLoads() {
    }

}
