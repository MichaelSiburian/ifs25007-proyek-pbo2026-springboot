package org.delcom.ifs25007springbootdelshare.domain.port;

import java.util.List;

/**
 * Penyedia model bahasa (Gemini, tiruan untuk tes, dst.). Aplikasi hanya bergantung pada port ini, sehingga
 * penyedia dapat diganti tanpa mengubah use case.
 *
 * <p>Seluruh isi {@link AiRequest} adalah daftar-putih (allowlist): hanya teks yang sengaja disusun untuk AI.
 * Entity seperti User atau Loan tidak pernah diserialisasi ke penyedia.
 */
public interface IAiProvider {

    /** Apakah penyedia ini siap dipakai (mis. kunci API tersedia). */
    boolean configured();

    /** Nama pendek penyedia untuk catatan audit, mis. "gemini". */
    String name();

    /**
     * Meminta jawaban teks dari model.
     *
     * @throws org.delcom.ifs25007springbootdelshare.domain.exception.DomainException bila gagal; pesannya aman
     *     ditampilkan kepada pengguna dan tidak memuat kunci, isi permintaan, maupun isi balasan penyedia
     */
    AiResponse generate(AiRequest request);

    enum Role { USER, MODEL }

    /** Satu pesan percakapan: hanya peran dan teks. */
    record AiMessage(Role role, String text) {}

    /**
     * Permintaan ke model.
     *
     * @param purpose pengenal tujuan untuk audit (mis. "need_suggestion"), bukan isi pesan
     * @param userId pengguna pemanggil untuk pembatasan laju dan audit; null untuk pemanggil sistem
     * @param json true bila jawaban harus berupa JSON
     */
    record AiRequest(String purpose, Integer userId, String systemPrompt, List<AiMessage> messages,
            double temperature, boolean json) {

        public AiRequest {
            messages = List.copyOf(messages);
        }
    }

    /** Jawaban model beserta jumlah token (0 bila penyedia tidak melaporkannya). */
    record AiResponse(String text, int inputTokens, int outputTokens) {}
}
