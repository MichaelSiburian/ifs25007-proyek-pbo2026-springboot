package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.adapter.json.Json;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.LongConsumer;
import java.util.regex.Pattern;

/**
 * Adapter Gemini API (generateContent, REST). Kunci API dikirim lewat header, bukan di URL, sehingga tidak
 * ikut tercatat di log URL. Pesan galat tidak pernah memuat kunci, isi permintaan, maupun isi balasan.
 *
 * <p>Permintaan diulang (dengan jeda yang berlipat dua) hanya untuk HTTP 429, HTTP 5xx, dan galat jaringan.
 */
public class GeminiProvider implements IAiProvider {

    public static final String DEFAULT_BASE_URL = "https://generativelanguage.googleapis.com";

    private static final Pattern MODEL = Pattern.compile("[A-Za-z0-9._-]{1,80}");
    private static final long BACKOFF_MS = 500;
    private static final String UNREADABLE = "Balasan AI tidak dapat dibaca.";

    private final HttpClient client;
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final Duration timeout;
    private final int maxRetries;
    private final LongConsumer sleeper;

    public GeminiProvider(HttpClient client, String baseUrl, String apiKey, String model, Duration timeout,
            int maxRetries, LongConsumer sleeper) {
        if (!MODEL.matcher(model).matches()) {
            throw new IllegalArgumentException("Nama model Gemini tidak valid.");
        }
        this.client = client;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.apiKey = apiKey;
        this.model = model;
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        this.sleeper = sleeper;
    }

    @Override
    public boolean configured() {
        return !apiKey.isBlank();
    }

    @Override
    public String name() {
        return "gemini";
    }

    @Override
    public AiResponse generate(AiRequest request) {
        if (!configured()) {
            throw new DomainException("Layanan AI belum dikonfigurasi.");
        }
        HttpRequest http = HttpRequest.newBuilder(URI.create(baseUrl + "/v1beta/models/" + model + ":generateContent"))
                .timeout(timeout)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body(request)))
                .build();
        for (int attempt = 0;; attempt++) {
            String failure;
            Throwable cause = null;
            try {
                HttpResponse<String> response = client.send(http, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if (status / 100 == 2) {
                    return parse(response.body());
                }
                if (status != 429 && status < 500) {
                    throw new DomainException("Layanan AI menolak permintaan (HTTP " + status + ").");
                }
                failure = "Layanan AI sedang sibuk atau bermasalah (HTTP " + status + ").";
            } catch (IOException e) {
                failure = "Layanan AI tidak dapat dihubungi.";
                cause = e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DomainException("Permintaan ke layanan AI dibatalkan.", e);
            }
            if (attempt >= maxRetries) {
                throw new DomainException(failure, cause);
            }
            sleeper.accept(BACKOFF_MS << attempt);
        }
    }

    /** Jeda antar percobaan ulang; bila thread diinterupsi, status interupsi dipulihkan dan jeda diakhiri. */
    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static String body(AiRequest request) {
        StringBuilder b = new StringBuilder("{\"systemInstruction\":{\"parts\":[{\"text\":")
                .append(Json.quote(request.systemPrompt())).append("}]},\"contents\":[");
        for (int i = 0; i < request.messages().size(); i++) {
            AiMessage m = request.messages().get(i);
            if (i > 0) {
                b.append(',');
            }
            b.append("{\"role\":\"").append(m.role() == Role.USER ? "user" : "model")
                    .append("\",\"parts\":[{\"text\":").append(Json.quote(m.text())).append("}]}");
        }
        b.append("],\"generationConfig\":{\"temperature\":").append(request.temperature());
        if (request.json()) {
            b.append(",\"responseMimeType\":\"application/json\"");
        }
        return b.append("}}").toString();
    }

    static AiResponse parse(String body) {
        Object root;
        try {
            root = Json.parse(body);
        } catch (IllegalArgumentException e) {
            throw new DomainException(UNREADABLE, e);
        }
        if (!(path(root, "candidates", 0, "content", "parts") instanceof List<?> parts)) {
            throw new DomainException("Layanan AI tidak memberi jawaban.");
        }
        StringBuilder text = new StringBuilder();
        for (Object part : parts) {
            if (path(part, "text") instanceof String t) {
                text.append(t);
            }
        }
        if (text.isEmpty()) {
            throw new DomainException("Layanan AI tidak memberi jawaban.");
        }
        return new AiResponse(text.toString(), tokens(root, "promptTokenCount"), tokens(root, "candidatesTokenCount"));
    }

    private static int tokens(Object root, String field) {
        return path(root, "usageMetadata", field) instanceof Number n ? n.intValue() : 0;
    }

    /** Menelusuri Map/List bersarang; mengembalikan null bila ada langkah yang tidak cocok. */
    private static Object path(Object node, Object... keys) {
        Object current = node;
        for (Object key : keys) {
            if (key instanceof String k && current instanceof Map<?, ?> map) {
                current = map.get(k);
            } else if (key instanceof Integer i && current instanceof List<?> list && i < list.size()) {
                current = list.get(i);
            } else {
                return null;
            }
        }
        return current;
    }
}
