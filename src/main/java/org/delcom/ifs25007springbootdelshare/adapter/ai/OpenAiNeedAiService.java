package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.adapter.json.MiniJson;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Adapter AI kompatibel OpenAI (chat completions) — endpoint, key, dan model dari konfigurasi. */
public class OpenAiNeedAiService implements INeedAiService {

    static final String SYSTEM_PROMPT = "Anda asisten DelShare, platform berbagi dan meminjamkan barang antar "
            + "mahasiswa IT Del. Dari program studi, angkatan, mata kuliah, dan cerita kebutuhan mahasiswa, "
            + "sebutkan barang pribadi sederhana yang mungkin mereka butuhkan (maksimal 8). "
            + "Kembalikan HANYA JSON array: [{\"name\":string,\"reason\":string}]. "
            + "name berupa nama barang singkat dalam Bahasa Indonesia huruf kecil (contoh: kalkulator, mouse).";

    private static final int MAX_NAME = 60;
    private static final int MAX_REASON = 200;

    private final HttpClient client;
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public OpenAiNeedAiService(HttpClient client, String endpoint, String apiKey, String model) {
        this.client = client;
        this.endpoint = endpoint.endsWith("/chat/completions") ? endpoint
                : endpoint.replaceAll("/+$", "") + "/chat/completions";
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public List<NeedSuggestion> suggest(NeedQuery q) {
        String user = "Program studi: " + q.prodi() + "\nAngkatan: " + q.angkatan() + "\nMata kuliah: "
                + String.join(", ", q.courses()) + "\nDibutuhkan: " + q.neededWhen() + "\nCerita: " + q.story();
        String body = "{\"model\":" + MiniJson.quote(model) + ",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":" + MiniJson.quote(SYSTEM_PROMPT) + "},"
                + "{\"role\":\"user\",\"content\":" + MiniJson.quote(user) + "}]}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new DomainException("Layanan AI gagal (HTTP " + response.statusCode() + ").");
            }
            return parse(response.body());
        } catch (IOException e) {
            throw new DomainException("Layanan AI tidak dapat dihubungi.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan ke layanan AI dibatalkan.", e);
        }
    }

    /** Mengambil isi balasan, membuang pagar markdown, lalu membaca array JSON; item tidak valid dibuang. */
    static List<NeedSuggestion> parse(String responseBody) {
        try {
            Map<?, ?> root = (Map<?, ?>) MiniJson.parse(responseBody);
            Map<?, ?> message = (Map<?, ?>) ((Map<?, ?>) ((List<?>) root.get("choices")).get(0)).get("message");
            String content = stripFence(String.valueOf(message.get("content")));
            List<NeedSuggestion> out = new ArrayList<>();
            for (Object o : (List<?>) MiniJson.parse(content)) {
                if (o instanceof Map<?, ?> m && m.get("name") instanceof String n && !n.isBlank()
                        && m.get("reason") instanceof String r && !r.isBlank()) {
                    out.add(new NeedSuggestion(cut(n.trim().toLowerCase(java.util.Locale.ROOT), MAX_NAME),
                            cut(r.trim(), MAX_REASON)));
                }
            }
            return out;
        } catch (RuntimeException e) {
            throw new DomainException("Balasan AI tidak dapat dibaca.", e);
        }
    }

    public static String stripFence(String text) {
        String t = text.trim();
        if (t.startsWith("```")) {
            int nl = t.indexOf('\n');
            t = nl < 0 ? "" : t.substring(nl + 1);
            if (t.endsWith("```")) {
                t = t.substring(0, t.length() - 3);
            }
        }
        return t.trim();
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
