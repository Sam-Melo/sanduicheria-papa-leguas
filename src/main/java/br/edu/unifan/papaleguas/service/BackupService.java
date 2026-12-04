package br.edu.unifan.papaleguas.service;

import br.edu.unifan.papaleguas.dao.JPAUtil;
import br.edu.unifan.papaleguas.exception.NegocioException;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * ROTINA DE COPIA DE SEGURANCA.
 * Usa o comando SCRIPT do H2, que grava todo o banco (tabelas + dados) em um .zip.
 *  - Backup manual: botao "Fazer copia de seguranca" no menu.
 *  - Backup automatico: toda vez que o sistema e fechado.
 *  - Mantem so as 30 copias mais recentes para nao lotar o disco.
 */
public class BackupService {

    private static final int MANTER_ULTIMAS = 30;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public Path fazerBackup() throws NegocioException {
        return fazerBackup(JPAUtil.PASTA_BACKUP);
    }

    public Path fazerBackup(Path pasta) throws NegocioException {
        try {
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve("backup_" + LocalDateTime.now().format(FORMATO) + ".zip");
            executarSql("SCRIPT TO '" + caminhoSql(arquivo.toFile()) + "' COMPRESSION ZIP");
            limparAntigos(pasta);
            return arquivo;
        } catch (NegocioException e) {
            throw e;
        } catch (Exception e) {
            throw new NegocioException("Não foi possível gerar a cópia de segurança: " + e.getMessage(), e);
        }
    }

    /** Apaga o banco atual e recarrega tudo a partir de um arquivo de backup. */
    public void restaurar(File arquivo) throws NegocioException {
        if (arquivo == null || !arquivo.exists()) {
            throw new NegocioException("Arquivo de backup não encontrado.");
        }
        fazerBackup(); // seguranca extra: guarda o estado atual antes de restaurar
        executarSql("DROP ALL OBJECTS");
        executarSql("RUNSCRIPT FROM '" + caminhoSql(arquivo) + "' COMPRESSION ZIP");
    }

    private void executarSql(String sql) throws NegocioException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.unwrap(Session.class).doWork(conexao -> {
                try (Statement st = conexao.createStatement()) {
                    st.execute(sql);
                }
            });
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new NegocioException("Falha na operação de backup/restauração: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    private String caminhoSql(File arquivo) {
        return arquivo.getAbsolutePath().replace("\\", "/").replace("'", "''");
    }

    private void limparAntigos(Path pasta) throws Exception {
        try (Stream<Path> arquivos = Files.list(pasta)) {
            List<Path> backups = arquivos
                    .filter(p -> p.getFileName().toString().startsWith("backup_"))
                    .sorted(Comparator.comparing(Path::getFileName).reversed())
                    .toList();
            for (int i = MANTER_ULTIMAS; i < backups.size(); i++) {
                Files.deleteIfExists(backups.get(i));
            }
        }
    }
}
