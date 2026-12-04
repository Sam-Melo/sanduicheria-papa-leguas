package br.edu.unifan.papaleguas.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Cria UMA fabrica de EntityManager para o sistema inteiro (ela e cara de criar).
 * O banco H2 fica em: [pasta do usuario]/PapaLeguas/dados/papaleguas.mv.db
 * Assim o executavel funciona em qualquer pasta do computador da sanduicheria.
 */
public final class JPAUtil {

    public static final Path PASTA_SISTEMA = Path.of(System.getProperty("user.home"), "PapaLeguas");
    public static final Path PASTA_DADOS = PASTA_SISTEMA.resolve("dados");
    public static final Path PASTA_BACKUP = PASTA_SISTEMA.resolve("backups");

    private static EntityManagerFactory fabrica;

    private JPAUtil() {
    }

    public static synchronized EntityManager getEntityManager() {
        if (fabrica == null || !fabrica.isOpen()) {
            fabrica = Persistence.createEntityManagerFactory("papaLeguasPU", configuracao());
        }
        return fabrica.createEntityManager();
    }

    private static Map<String, Object> configuracao() {
        Map<String, Object> props = new HashMap<>();
        // Nos testes usamos um banco em memoria passando -Dpapaleguas.db.url=jdbc:h2:mem:teste
        String url = System.getProperty("papaleguas.db.url");
        if (url == null) {
            try {
                Files.createDirectories(PASTA_DADOS);
                Files.createDirectories(PASTA_BACKUP);
            } catch (Exception e) {
                throw new IllegalStateException("Não foi possível criar a pasta de dados: " + PASTA_DADOS, e);
            }
            url = "jdbc:h2:file:" + PASTA_DADOS.resolve("papaleguas").toAbsolutePath();
        }
        props.put("jakarta.persistence.jdbc.url", url);
        return props;
    }

    public static synchronized void fechar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
    }
}
