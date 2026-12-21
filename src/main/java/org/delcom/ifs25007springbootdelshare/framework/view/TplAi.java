package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.bot;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.hd;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.AiSearchRecord;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.AiSearchCommand;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.Recommendation;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Markup AI Search (R.aiin, R.aiproc, R.airesult pada index.html prototipe). */
final class TplAi {

    private TplAi() {
    }

    static final String OKI = "<svg width=\"18\" height=\"18\"><path d=\"M3 9l4 4 8-9\" fill=\"none\" stroke=\"#fff\""
            + " stroke-width=\"3\"/></svg>";

    private static String opts(List<String> values, String selected, String placeholder) {
        StringBuilder b = new StringBuilder("<option value=\"\">" + placeholder + "</option>");
        for (String v : values) {
            b.append("<option").append(v.equals(selected) ? " selected" : "").append(">").append(esc(v)).append("</option>");
        }
        return b.toString();
    }

    /** Formulir AI Search; cmd berisi isian sebelumnya (boleh null). */
    static String input(User me, List<String> prodi, List<String> angkatan, List<String> courses, AiSearchCommand cmd,
            List<AiSearchRecord> history, LocalDate today) {
        return input(me, prodi, angkatan, courses, cmd, history, today, "", "");
    }

    /**
     * Formulir dengan konteks akademik: note menjelaskan asal daftar mata kuliah, sem adalah semester pilihan manual
     * ("" = sesuai angkatan). Tombol "Muat mata kuliah" memuat ulang daftar untuk prodi, angkatan, dan semester terpilih.
     */
    static String input(User me, List<String> prodi, List<String> angkatan, List<String> courses, AiSearchCommand cmd,
            List<AiSearchRecord> history, LocalDate today, String note, String sem) {
        String p = cmd == null ? me.prodi() : cmd.prodi();
        String a = cmd == null ? me.angkatan() : cmd.angkatan();
        List<String> mk = cmd == null ? List.of() : cmd.courses();
        String when = cmd == null ? "" : cmd.neededWhen();
        boolean fixed = "Hari ini".equals(when) || "Besok".equals(when);
        StringBuilder sheet = new StringBuilder("<div class=\"ov\" id=\"ovmk\" hidden><div class=\"sh\"><h3>Pilih mata kuliah</h3>");
        for (String m : courses) {
            sheet.append("<label style=\"display:flex;gap:10px;padding:8px 0\"><input type=\"checkbox\" name=\"mk\" data-multi value=\"")
                    .append(esc(m)).append("\"").append(mk.contains(m) ? " checked" : "").append(">").append(esc(m))
                    .append("</label>");
        }
        sheet.append("<button class=\"btn bw\" data-toggle=\"ovmk\">Selesai</button></div></div>");
        String side = "<div class=\"cd dn\"><h3>Bagaimana AI bekerja?</h3><ol style=\"padding-left:18px;line-height:1.8\">"
                + "<li>Memahami kebutuhanmu</li><li>Menyusun daftar kebutuhan</li><li>Memeriksa ketersediaan</li></ol>"
                + "<div class=\"sm\">AI hanya memberi rekomendasi berdasarkan prodi, angkatan, mata kuliah, dan stok yang ada"
                + " di DelShare.</div></div>";
        return hd("AI Search", "") + "<div class=\"g2 rs\" style=\"grid-template-columns:1fr 340px;align-items:start\">"
                + "<div class=\"cd\" data-scope><div class=\"row\" style=\"background:#D8DFDA;color:#111;border-radius:10px;"
                + "padding:10px;font-weight:500\">" + bot("width:44px;flex:none") + "<span>Lengkapi data akademik anda maka AI"
                + " akan secara otomatis memproses daftar barang yang biasa dibutuhkan, lalu mengecek ketersediaannya.</span>"
                + "</div><div class=\"g2\"><div><label class=\"l\">Program Studi<i>*</i></label><select class=\"in\""
                + " name=\"prodi\">" + opts(prodi, p, "Pilih program studi") + "</select></div><div><label class=\"l\">"
                + "Angkatan<i>*</i></label><select class=\"in\" name=\"angkatan\">" + opts(angkatan, a, "Pilih tahun angkatan")
                + "</select></div></div>" + semesterPicker(sem, note) + "<label class=\"l\">Mata kuliah<i>*</i></label><div class=\"in\" data-toggle=\"ovmk\""
                + " data-sum=\"mk\" data-ph=\"Bisa memilih lebih dari satu\" style=\"cursor:pointer;color:var("
                + (mk.isEmpty() ? "--mu" : "--tx") + ")\">" + (mk.isEmpty() ? "Bisa memilih lebih dari satu"
                        : esc(String.join(", ", mk))) + "</div>" + sheet
                + "<label class=\"l\">Ceritakan kebutuhan anda <small>(opsional)</small></label><textarea class=\"in\""
                + " name=\"story\" rows=\"5\" placeholder=\"Contoh: besok kami praktikum aok dan saya tidak punya mouse juga"
                + " kalkulator, bisa tolong carikan apakah produk tersebut tersedia? juga beberapa alat tulis untuk menulis"
                + " laprak jarkom\">" + esc(cmd == null ? "" : cmd.story()) + "</textarea>"
                + "<label class=\"l\">Dibutuhkan kapan<i>*</i></label><input type=\"hidden\" name=\"when\" value=\""
                + (fixed ? esc(when) : "") + "\"><div class=\"row\" style=\"flex-wrap:wrap\"><button class=\"chip"
                + ("Hari ini".equals(when) ? " on" : "") + "\" data-pv=\"when\" data-val=\"Hari ini\">Hari ini</button>"
                + "<button class=\"chip" + ("Besok".equals(when) ? " on" : "") + "\" data-pv=\"when\" data-val=\"Besok\">"
                + "Besok</button><label class=\"chip\" style=\"position:relative\">Pilih tanggal " + Icons.i("calendar") + "<input type=\"date\""
                + " name=\"wdate\" min=\"" + today + "\" style=\"position:absolute;inset:0;opacity:0;width:100%\"></label>"
                + "</div><div class=\"er\" id=\"aie\"></div><button class=\"btn bb\" style=\"padding:12px 24px\""
                + act("run", "") + ">Cari dengan AI</button></div><div>" + side + history(history) + "</div></div>";
    }

    /** Pilihan semester manual, tombol muat ulang, dan keterangan asal daftar mata kuliah. */
    private static String semesterPicker(String sem, String note) {
        StringBuilder b = new StringBuilder("<label class=\"l\" for=\"ai-sem\">Semester</label><div class=\"row\" style=\"flex-wrap:wrap\">"
                + "<select class=\"in\" id=\"ai-sem\" name=\"sem\" style=\"flex:1;min-width:160px\"><option value=\"\">Sesuai angkatan</option>");
        for (int n = 1; n <= 8; n++) {
            b.append("<option value=\"").append(n).append("\"").append(String.valueOf(n).equals(sem) ? " selected" : "")
                    .append(">Semester ").append(n).append("</option>");
        }
        return b.append("</select><button class=\"btn bo bs\"").append(act("ctx", ""))
                .append(">Muat mata kuliah</button></div><div class=\"sm\" id=\"aictx\">").append(esc(note))
                .append("</div>").toString();
    }

    /** Riwayat pencarian tersimpan (fitur versi Spring Boot) dalam gaya kartu prototipe. */
    private static String history(List<AiSearchRecord> records) {
        if (records.isEmpty()) {
            return "";
        }
        LocalDateTime now = LocalDateTime.now();
        StringBuilder b = new StringBuilder("<div class=\"cd\" style=\"margin-top:16px\"><h3>Pencarian tersimpan</h3>");
        for (AiSearchRecord r : records) {
            b.append("<div class=\"li\" style=\"display:block\"><b>").append(esc(r.courses())).append("</b> · ")
                    .append(esc(r.neededWhen())).append("<div class=\"sm\">")
                    .append(esc(r.suggestions().isBlank() ? "Tanpa rekomendasi" : r.suggestions()))
                    .append(" · ").append(Formatters.ago(r.createdAt(), now)).append("</div></div>");
        }
        return b.append("</div>").toString();
    }

    private static String summary(AiSearchCommand c) {
        return esc(c.prodi()) + " - Angkatan " + esc(c.angkatan()) + "<br>Mata kuliah: " + esc(String.join(", ", c.courses()))
                + "<br>Dibutuhkan " + esc(c.neededWhen().toLowerCase());
    }

    /** Layar proses (R.aiproc); langkah dicentang oleh skrip kecil di sisi klien. */
    static String process(AiSearchCommand c) {
        String[][] steps = {{"Memahami kebutuhanmu", "Prodi, angkatan, mata kuliah"},
            {"Menyusun daftar kebutuhan", "Barang yang biasa dipakai oleh prodi dan angkatanmu"},
            {"Memeriksa ketersediaan", "Stok, jadwal pinjam, metode berbagi"}};
        StringBuilder s = new StringBuilder();
        for (int n = 0; n < steps.length; n++) {
            s.append("<div class=\"stp\"><div class=\"ck\" id=\"s").append(n).append("\"><span class=\"sp\" style=\"width:"
                    + "18px;height:18px;border-width:3px\"></span></div><div><b>").append(steps[n][0])
                    .append("</b><div class=\"sm\">").append(steps[n][1]).append("</div></div></div>");
        }
        return hd("AI Proses", "") + "<div style=\"max-width:560px;margin:0 auto\"><div style=\"background:#FFD273;color:#111;"
                + "border-radius:12px;padding:12px 16px;margin-left:auto;width:fit-content;max-width:90%;font-weight:500\">"
                + summary(c) + "</div><p style=\"margin:22px 0\">AI sedang mencarikan daftar barang tersedia untuk"
                + " kebutuhanmu...</p>" + s + "<div class=\"sm\">Biasanya membutuhkan waktu 10 detik</div>"
                + "<div class=\"c\" style=\"margin-top:30px\"><button class=\"btn br\"" + act("cancel", "")
                + ">Batal</button></div></div>";
    }

    /** Hasil rekomendasi (R.airesult) + tombol simpan riwayat. */
    static String result(AiSearchCommand c, List<Recommendation> recs, boolean saved) {
        StringBuilder r = new StringBuilder();
        for (Recommendation x : recs) {
            Item i = x.item();
            if (x.available()) {
                r.append("<div class=\"cd row\" style=\"margin-bottom:12px\"><div style=\"width:96px;height:84px;"
                        + "border-radius:10px;overflow:hidden;flex:none\">").append(Tpl.ph(i, 84))
                        .append("</div><div style=\"flex:1\"><b style=\"font-size:16px\">").append(esc(i.name()))
                        .append("</b><div class=\"sm\">Kategori: ").append(i.category().label()).append(" · Status: ")
                        .append(Tpl.dot(i.status())).append(" ").append(i.status().label())
                        .append("</div><div style=\"margin-top:4px\">").append(Icons.i("bulb")).append(" ").append(esc(x.reason()))
                        .append("</div></div><button class=\"btn bb bs\"").append(go("item/" + i.id()))
                        .append(">Lihat detail</button></div>");
            } else {
                String q = URLEncoder.encode(x.suggestedName().toLowerCase(), StandardCharsets.UTF_8);
                r.append("<div class=\"cd row\" style=\"margin-bottom:12px\"><div style=\"width:96px;height:84px;"
                        + "border-radius:10px;overflow:hidden;flex:none;background:var(--in);display:flex;align-items:center;"
                        + "justify-content:center;font-size:36px\">" + (x.suggestedName().equalsIgnoreCase("Penggaris")
                        ? "<img src=\"/icons/ruler.jpg\" alt=\"\" style=\"width:100%;height:100%;object-fit:cover\">" : Icons.i("help", 28)) + "</div><div style=\"flex:1\"><b style=\"font-size:16px\">")
                        .append(esc(x.suggestedName())).append("</b><div>").append(Icons.i("bulb")).append(" Disarankan, tapi belum tersedia</div></div>")
                        .append("<button class=\"btn bo bs\"").append(go("search?q=" + q)).append(">Telusuri</button></div>");
            }
        }
        if (recs.isEmpty()) {
            r.append("<div class=\"cd c sm\">Belum ada rekomendasi untuk kebutuhan ini.</div>");
        }
        return hd("Rekomendasi AI", "") + "<div style=\"max-width:760px\"><div class=\"cd\" style=\"background:#D8DFDA;"
                + "color:#111;position:relative\"><div>Pencarianmu</div><b style=\"font-size:18px\">" + esc(c.prodi())
                + " - " + esc(c.angkatan()) + "</b><div>Mata kuliah: " + esc(String.join(", ", c.courses())) + "</div><a"
                + act("edit", "") + " style=\"position:absolute;right:18px;top:18px;font-weight:700;cursor:pointer\">Ubah</a>"
                + "</div><div class=\"row\" style=\"margin:16px 0;align-items:flex-start\">" + bot("width:38px")
                + "<div style=\"background:var(--in);padding:8px 12px;border-radius:10px\">Berikut daftar barang sesuai"
                + " kebutuhan kamu yang disusun AI berdasarkan prodi, angkatan, mata kuliah, dan ketersediaan barang.</div>"
                + "</div>" + r + "<div class=\"row\" style=\"justify-content:center;margin-top:8px\">"
                + (saved ? "<span class=\"pill pg\">" + Icons.i("check") + " Hasil tersimpan</span>"
                        : "<button class=\"btn bo bs\"" + act("save", "") + ">Simpan hasil</button>")
                + "<button class=\"btn bo bs\"" + act("again", "") + ">Ulangi</button></div>"
                + "<div class=\"c\" style=\"margin-top:20px;font-weight:600;color:var(--mu)\">Ada kebutuhan lain?<br><a"
                + go("search") + " style=\"font-size:17px;font-weight:700;cursor:pointer\">Mencari</a></div></div>";
    }
}
