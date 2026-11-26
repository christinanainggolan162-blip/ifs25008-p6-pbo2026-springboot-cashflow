package org.delcom.ifs25008springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25008springbootcashflow.config.AppConfig;
import org.delcom.ifs25008springbootcashflow.domain.entity.Role;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppTest {
    @Test
    void dotEnvLoadsOnlyMissingKeysAndSkipsComments(@TempDir Path dir) throws Exception {
        Path env = dir.resolve(".env");
        Files.writeString(env, "# komentar\n\nCF_TEST_A=satu\nCF_TEST_B = \"dua dua\"\nCF_TEST_C='tiga'\nbaris-tanpa-sama\n=kosong\nCF_TEST_A=timpa\n");
        DotEnv.load(env);
        assertEquals("satu", System.getProperty("CF_TEST_A"));
        assertEquals("dua dua", System.getProperty("CF_TEST_B"));
        assertEquals("tiga", System.getProperty("CF_TEST_C"));
        DotEnv.load(dir.resolve("tidak-ada.env")); // file tidak ada: diabaikan
        DotEnv.load(dir); // bukan file reguler: diabaikan
        DotEnv.load(); // .env default (boleh ada / tidak)
        System.clearProperty("CF_TEST_A");
        System.clearProperty("CF_TEST_B");
        System.clearProperty("CF_TEST_C");
    }

    @Test
    void appConfigWiresBeansAndSeedsAdmin(@TempDir Path dir) throws Exception {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        DataSource ds = h2;

        AppConfig cfg = new AppConfig();
        IUserRepository users = cfg.userRepository(ds);
        var txs = cfg.transactionRepository(ds, users);
        var ai = cfg.financeAiService("http://x", "k1", "m");
        var storage = cfg.fileStorage(dir.resolve("uploads").toString());
        assertNotNull(cfg.financePresenter());
        var auth = cfg.authUseCase(users);
        assertNotNull(cfg.userUseCase(users));
        assertNotNull(cfg.financeUseCase(txs));
        assertNotNull(cfg.financeAiUseCase(ai, txs));

        cfg.seedRootAdmin(auth, "admin", "admin").run(null);
        assertEquals(Role.ADMIN, users.findByUsername("admin").orElseThrow().role());
        assertNotNull(cfg.uploadsResourceConfigurer(storage));
    }
}
