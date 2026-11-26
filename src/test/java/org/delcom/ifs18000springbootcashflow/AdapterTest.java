package org.delcom.ifs18000springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs18000springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs18000springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs18000springbootcashflow.adapter.ai.SimpleJson;
import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs18000springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs18000springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs18000springbootcashflow.domain.entity.*;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdapterTest {
    @Test
    void inMemoryRepositories() {
        UserRepository users = new UserRepository();
        User saved = users.save(new User(null, "Budi", "h", "B", Role.USER, null));
        assertEquals(1, saved.id());
        assertTrue(users.findByUsername("budi").isPresent());
        assertTrue(users.findByUsername("zzz").isEmpty());
        users.save(saved.withFullName("B2"));
        assertEquals("B2", users.findById(1).orElseThrow().fullName());
        users.save(new User(10, "x", "h", "X", Role.USER, null));
        assertEquals(11, users.save(new User(null, "y", "h", "Y", Role.USER, null)).id());
        assertEquals(3, users.findAll().size());
        users.deleteById(10);
        assertTrue(users.findById(10).isEmpty());

        TransactionRepository txs = new TransactionRepository();
        LocalDateTime t = LocalDateTime.of(2026, 1, 1, 0, 0);
        txs.save(new Transaction(null, 1, "a", 1, TransactionType.INCOME, null, t));
        txs.save(new Transaction(null, 1, "b", 1, TransactionType.INCOME, null, t.plusMinutes(1)));
        txs.save(new Transaction(null, 2, "c", 1, TransactionType.INCOME, null, t));
        assertEquals(List.of("b", "a"), txs.findByUserId(1).stream().map(Transaction::description).toList());
    }

    @Test
    void presenter() {
        FinancePresenter p = new FinancePresenter();
        assertEquals("Rp 1,000,000.00", p.formatMoney(1_000_000));
        assertEquals("Rp 0.00", p.formatMoney(0));
        assertEquals("Saldo: Rp -25,000.00", p.formatBalance(-25_000));
        Transaction in = new Transaction(1, 1, "Gaji", 5000, TransactionType.INCOME, null, LocalDateTime.of(2026, 11, 24, 8, 5));
        Transaction ex = new Transaction(2, 1, "Kopi", 18000, TransactionType.EXPENSE, null, LocalDateTime.now());
        assertEquals("+ Rp 5,000.00", p.formatSigned(in));
        assertEquals("- Rp 18,000.00", p.formatSigned(ex));
        assertTrue(p.formatDate(in.createdAt()).contains("2026"));
        assertEquals("-", p.formatDate(null));
        assertTrue(p.addedMessage(in).contains("Pemasukan"));
        assertTrue(p.deletedMessage(ex).contains("Kopi"));
        assertTrue(p.aiSavedMessage(3).startsWith("3"));
    }

    @Test
    void simpleJson() {
        Object v = SimpleJson.parse(" {\"a\":[1,2.5,-3e2,true,false,null,\"x\\ny\\u0041\"],\"b\":{},\"c\":[]} ");
        Map<?, ?> m = (Map<?, ?>) v;
        assertEquals(7, ((List<?>) m.get("a")).size());
        assertTrue(((Map<?, ?>) m.get("b")).isEmpty());
        assertTrue(((List<?>) m.get("c")).isEmpty());
        assertEquals("x\nyA", ((List<?>) m.get("a")).get(6));
        String raw = "a\"b\\c\n\r\t\u0001d";
        assertEquals(raw, SimpleJson.parse("\"" + SimpleJson.escape(raw) + "\""));
        assertEquals("\b\f/", SimpleJson.parse("\"\\b\\f\\/\""));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse("[1] x"));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse(""));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse("[1,"));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse("\"abc"));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse("@"));
        assertThrows(IllegalArgumentException.class, () -> SimpleJson.parse("{\"a\" 1}"));
    }

    private static String chat(String content) {
        return "{\"choices\":[{\"message\":{\"content\":\"" + SimpleJson.escape(content) + "\"}}]}";
    }

    @Test
    void openAiParsing() throws Exception {
        String content = "Berikut:\n```json\n[{\"description\":\"Gaji\",\"amount\":\"Rp 5.000.000\",\"type\":\"pemasukan\"},"
                + "{\"description\":\"Kopi\",\"amount\":18000,\"type\":\"EXPENSE\"},"
                + "{\"description\":\"\",\"amount\":5,\"type\":\"INCOME\"},"
                + "{\"description\":\"neg\",\"amount\":-7,\"type\":\"INCOME\"},"
                + "{\"description\":\"bad\",\"amount\":5,\"type\":\"???\"},"
                + "{\"description\":\"nan\",\"amount\":true,\"type\":\"INCOME\"},"
                + "{\"description\":\"kosong\",\"amount\":\"abc\",\"type\":\"INCOME\"},"
                + "5]\n```";
        List<AiGeneratedTransaction> r = OpenAiFinanceService.parseResponse(chat(content));
        assertEquals(3, r.size());
        assertEquals(5_000_000L, r.get(0).amount());
        assertEquals(TransactionType.INCOME, r.get(0).type());
        assertEquals(18000L, r.get(1).amount());
        assertEquals(7L, r.get(2).amount()); // jumlah negatif dari AI dinormalkan ke nilai absolut

        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse("bukan json"));
        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse("{\"choices\":[]}"));
        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse("{\"choices\":[{\"message\":{}}]}"));
        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse(chat("tanpa array")));
        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse(chat("[ {rusak ]")));
        assertThrows(DomainException.class, () -> OpenAiFinanceService.parseResponse(chat("[]")));
    }

    @Test
    void openAiServiceUsesPostAndValidatesConfig() throws Exception {
        for (OpenAiFinanceService bad : List.of(
                new OpenAiFinanceService("", "k1", "m"),
                new OpenAiFinanceService("http://x", "", "m"),
                new OpenAiFinanceService("http://x", "key", "m"),
                new OpenAiFinanceService("http://x", "k1", ""),
                new OpenAiFinanceService(null, null, null))) {
            DomainException e = assertThrows(DomainException.class, () -> bad.generateTransactions("x"));
            assertTrue(e.getMessage().contains(".env"));
        }
        String[] seen = new String[3];
        OpenAiFinanceService svc = new OpenAiFinanceService("http://host/api/v1//", " k1 ", " model-x ") {
            @Override
            protected String post(String url, String body, String apiKey) {
                seen[0] = url;
                seen[1] = body;
                seen[2] = apiKey;
                return chat("[{\"description\":\"Kopi \\\"enak\\\"\",\"amount\":18000,\"type\":\"EXPENSE\"}]");
            }
        };
        List<AiGeneratedTransaction> r = svc.generateTransactions("beli kopi 18 ribu");
        assertEquals("http://host/api/v1/chat/completions", seen[0]);
        assertEquals("k1", seen[2]);
        assertTrue(seen[1].contains("\"model\":\"model-x\""));
        assertTrue(seen[1].contains("beli kopi 18 ribu"));
        assertEquals("Kopi \"enak\"", r.get(0).description());
    }

    @Test
    void openAiRealPostFailsGracefully() {
        // port tertutup -> IOException dibungkus DomainException (tanpa jaringan eksternal)
        OpenAiFinanceService svc = new OpenAiFinanceService("http://127.0.0.1:1", "k1", "m");
        DomainException e = assertThrows(DomainException.class, () -> svc.generateTransactions("x"));
        assertTrue(e.getMessage().startsWith("Gagal menghubungi server AI"));
    }

    @Test
    void inMemoryAiStub() {
        assertEquals(2, new InMemoryFinanceAiService().generateTransactions("apa saja").size());
    }

    @Test
    void fileStorage(@TempDir Path dir) throws Exception {
        FileStorage fs = new FileStorage(dir.resolve("up").toString());
        assertTrue(Files.isDirectory(fs.root()));
        String path = fs.store("Foto.PNG", new byte[]{1, 2, 3});
        assertTrue(path.startsWith("uploads/") && path.endsWith(".png"));
        assertTrue(Files.exists(fs.root().resolve(path.substring("uploads/".length()))));
        assertThrows(ValidationException.class, () -> fs.store("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> fs.store("a.png", null));
        assertThrows(ValidationException.class, () -> fs.store("a.png", new byte[(int) FileStorage.MAX_BYTES + 1]));
        assertThrows(ValidationException.class, () -> fs.store("a.exe", new byte[]{1}));
        assertThrows(ValidationException.class, () -> fs.store("noext", new byte[]{1}));
        assertThrows(ValidationException.class, () -> fs.store(null, new byte[]{1}));
    }
}
