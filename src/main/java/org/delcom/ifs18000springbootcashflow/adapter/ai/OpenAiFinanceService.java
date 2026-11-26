package org.delcom.ifs18000springbootcashflow.adapter.ai;

import org.delcom.ifs18000springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Adapter HTTP ke API OpenAI-compatible (POST {endpoint}/chat/completions). */
public class OpenAiFinanceService implements IFinanceAiService {
    static final String SYSTEM_PROMPT = "Kamu adalah asisten pencatat keuangan pribadi. "
            + "Ubah teks pengguna menjadi daftar transaksi. Balas HANYA dengan JSON array tanpa teks lain, "
            + "format: [{\"description\":\"keterangan singkat\",\"amount\":15000,\"type\":\"EXPENSE\"}]. "
            + "amount = bilangan bulat rupiah tanpa titik/koma/simbol, selalu positif. "
            + "type = INCOME untuk pemasukan atau EXPENSE untuk pengeluaran.";

    private final String endpoint;
    private final String key;
    private final String model;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public OpenAiFinanceService(String endpoint, String key, String model) {
        this.endpoint = endpoint == null ? "" : endpoint.trim();
        this.key = key == null ? "" : key.trim();
        this.model = model == null ? "" : model.trim();
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (endpoint.isEmpty() || key.isEmpty() || key.equals("key") || model.isEmpty()) {
            throw new DomainException("Konfigurasi AI belum lengkap. Isi OPENAI_ENDPOINT, OPENAI_KEY, "
                    + "dan OPENAI_MODEL di file .env lalu restart aplikasi.");
        }
        String url = endpoint.replaceAll("/+$", "") + "/chat/completions";
        return parseResponse(post(url, buildRequestBody(model, prompt), key));
    }

    static String buildRequestBody(String model, String prompt) {
        return "{\"model\":\"" + SimpleJson.escape(model) + "\",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + SimpleJson.escape(SYSTEM_PROMPT) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + SimpleJson.escape(prompt) + "\"}]}";
    }

    /** Dipisahkan agar dapat di-override pada unit test (tanpa jaringan). */
    protected String post(String url, String body, String apiKey) throws DomainException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new DomainException("Server AI membalas HTTP " + response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi server AI: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan", e);
        }
    }

    /** Membaca balasan chat-completions lalu mengekstrak array transaksi. */
    @SuppressWarnings("unchecked")
    public static List<AiGeneratedTransaction> parseResponse(String responseBody) throws DomainException {
        String content;
        try {
            Map<String, Object> root = (Map<String, Object>) SimpleJson.parse(responseBody);
            List<Object> choices = (List<Object>) root.get("choices");
            Map<String, Object> message = (Map<String, Object>) ((Map<String, Object>) choices.get(0)).get("message");
            content = (String) message.get("content");
        } catch (RuntimeException e) {
            throw new DomainException("Format balasan AI tidak dikenali", e);
        }
        return parseContent(content);
    }

    @SuppressWarnings("unchecked")
    static List<AiGeneratedTransaction> parseContent(String content) throws DomainException {
        if (content == null) {
            throw new DomainException("Balasan AI kosong");
        }
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        if (start < 0 || end <= start) {
            throw new DomainException("Balasan AI bukan JSON array");
        }
        List<Object> array;
        try {
            array = (List<Object>) SimpleJson.parse(content.substring(start, end + 1));
        } catch (RuntimeException e) {
            throw new DomainException("JSON dari AI tidak valid", e);
        }
        List<AiGeneratedTransaction> result = new ArrayList<>();
        for (Object o : array) {
            if (!(o instanceof Map<?, ?> m)) {
                continue;
            }
            Object desc = m.get("description");
            TransactionType type = TransactionType.parse(String.valueOf(m.get("type")));
            long amount = toAmount(m.get("amount"));
            if (desc instanceof String d && !d.isBlank() && amount > 0 && type != null) {
                result.add(new AiGeneratedTransaction(d.trim(), amount, type));
            }
        }
        if (result.isEmpty()) {
            throw new DomainException("AI tidak menghasilkan transaksi yang valid");
        }
        return result;
    }

    private static long toAmount(Object value) {
        if (value instanceof BigDecimal b) {
            return b.abs().longValue();
        }
        if (value instanceof String text) {
            String digits = text.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? 0 : Long.parseLong(digits);
        }
        return 0;
    }
}
