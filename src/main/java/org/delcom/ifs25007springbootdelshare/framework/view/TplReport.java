package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.hd;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionCheck;
import org.delcom.ifs25007springbootdelshare.domain.entity.Report;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportType;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase.Advice;
import java.time.LocalDate;
import java.util.List;

/** Markup Laporkan masalah, Riwayat laporan, dan Status laporan (R.report, R.reports, R.rstatus). */
final class TplReport {

    private TplReport() {
    }

    static String pill(ReportStatus s) {
        return "<span class=\"pill " + (s == ReportStatus.SELESAI ? "pg" : s == ReportStatus.DITINJAU ? "pb" : "py") + "\">"
                + s.label() + "</span>";
    }

    static String form(List<String> itemNames, LocalDate today) {
        StringBuilder names = new StringBuilder("<option value=\"\">Contoh: Kalkulator</option>");
        for (String n : itemNames) {
            names.append("<option>").append(esc(n)).append("</option>");
        }
        return hd("Laporkan masalah", "<button class=\"btn bo bs\"" + go("reports") + ">Riwayat laporan</button>")
                + "<div class=\"cd\" style=\"max-width:680px\" data-scope><label class=\"l\" style=\"margin-top:0\">Apa yang terjadi?"
                + "<i>*</i></label><input type=\"hidden\" name=\"type\" value=\"RUSAK\"><div class=\"row\"><button class=\"chip on\""
                + " data-pv=\"type\" data-val=\"RUSAK\" style=\"padding:8px 28px\">Rusak</button><button class=\"chip\" data-pv=\"type\""
                + " data-val=\"HILANG\" style=\"padding:8px 28px\">Hilang</button></div><label class=\"l\">Barang<i>*</i></label>"
                + "<select class=\"in\" name=\"item\">" + names + "</select><label class=\"l\">Kronologi<i>*</i></label><textarea"
                + " class=\"in\" name=\"chronology\" rows=\"4\" placeholder=\"Kapan, di mana dan apa yang terjadi...\"></textarea>"
                + "<div class=\"g2\"><div><label class=\"l\">Tanggal kejadian<i>*</i></label><input class=\"in\" type=\"date\" name=\"date\""
                + " max=\"" + today + "\"></div><div><label class=\"l\">Lokasi kejadian<i>*</i></label><input class=\"in\""
                + " name=\"location\"></div></div><label class=\"l\">Bukti<i>*</i></label>" + Tpl2.slots("rp", 3)
                + "<div class=\"sm\" style=\"margin:8px 0\">Ket: minimal 1 foto</div><label style=\"display:flex;gap:8px;font-size:13px\">"
                + "<input type=\"checkbox\" name=\"agree\">Saya menyatakan bahwa informasi ini benar</label><div class=\"er\" id=\"rer\">"
                + "</div><div class=\"row\"><button class=\"btn bb\"" + act("submit", "") + ">Kirim laporan</button><button class=\"btn br\""
                + act("back", "") + ">Batal</button></div></div>";
    }

    static String list(List<Report> mine) {
        StringBuilder b = new StringBuilder();
        for (Report r : mine) {
            b.append("<div class=\"cd row\" style=\"margin-bottom:10px;cursor:pointer\"").append(go("report-detail/" + r.id()))
                    .append("><div style=\"flex:1\"><b>").append(r.type().label()).append(": ").append(esc(r.itemName()))
                    .append("</b><div class=\"sm\">").append(Formatters.date(r.createdAt().toLocalDate())).append("</div></div>")
                    .append(pill(r.status())).append("</div>");
        }
        return hd("Riwayat laporan", "") + (mine.isEmpty() ? "<div class=\"cd c sm\" style=\"padding:40px\">Belum ada laporan.</div>"
                : b.toString());
    }

    private static String step(String title, String text, String icon, boolean pending) {
        return "<div class=\"stp\"><div class=\"ck\"" + (pending ? " style=\"background:var(--in);color:var(--mu)\"" : "") + ">" + icon
                + "</div><div><b>" + title + "</b><div class=\"sm\">" + esc(text) + "</div></div></div>";
    }

    private static String shots(ConditionCheck c, String title) {
        StringBuilder b = new StringBuilder();
        c.photos().stream().limit(2).forEach(x -> b.append("<img src=\"").append(esc(x))
                .append("\" alt=\"\" style=\"width:48%;height:70px;object-fit:cover;border-radius:6px\">"));
        return "<div style=\"flex:1\"><div class=\"sm\"><b>" + title + "</b></div><div class=\"row\" style=\"margin-top:4px\">" + b
                + "</div><div class=\"sm\">Kondisi: " + c.level().label() + "</div></div>";
    }

    static String status(Report r, Advice advice) {
        int n = r.status().ordinal();
        String ok = TplAi.OKI;
        String spin = "<span class=\"sp\" style=\"width:18px;height:18px;border-width:3px\"></span>";
        String t0 = "Dikirim " + Formatters.date(r.createdAt().toLocalDate()) + " " + Formatters.time(r.createdAt().toLocalTime());
        StringBuilder photos = new StringBuilder();
        for (String p : r.photos()) {
            photos.append("<a href=\"").append(esc(p)).append("\" target=\"_blank\" rel=\"noopener\"><img src=\"").append(esc(p))
                    .append("\" alt=\"Bukti\" style=\"width:90px;height:70px;object-fit:cover;border-radius:8px\"></a>");
        }
        StringBuilder steps = new StringBuilder();
        for (String s : advice.steps()) {
            steps.append("<li>").append(esc(s)).append("</li>");
        }
        String compare = advice.before().isEmpty() && advice.after().isEmpty()
                ? "<div class=\"sm\">Belum ada dokumentasi kondisi awal/akhir untuk barang ini.</div>"
                : "<div class=\"row\" style=\"align-items:flex-start\">" + advice.before().map(c -> shots(c, "Kondisi awal")).orElse("")
                        + advice.after().map(c -> shots(c, "Kondisi kini")).orElse("") + "</div>";
        return hd("Status laporan", "") + "<div class=\"cd\" style=\"max-width:520px;margin:0 auto\"><div class=\"c\">" + Tpl2.chk(90)
                + "<h2 style=\"color:var(--sk);margin:6px 0 4px\">Laporan Terkirim!</h2><div class=\"sm\" style=\"margin-bottom:16px\">"
                + r.type().label() + ": " + esc(r.itemName()) + " · " + esc(r.location()) + "</div></div>"
                + step("Diterima", t0, ok, false)
                + step("Ditinjau admin", "Ketika jam akademik sedang berlangsung", n >= 1 ? (n == 1 ? spin : ok) : "·", n < 1)
                + step("Selesai", r.resolution() != null ? r.resolution() : "Hasil dan tindak lanjut dicatat", n == 2 ? ok : "·", n < 2)
                + "<div class=\"sm\" style=\"margin:12px 0\">" + esc(r.chronology()) + "</div>"
                + (photos.length() > 0 ? "<div class=\"row\" style=\"margin-bottom:12px\">" + photos + "</div>" : "")
                + "<div class=\"row\" style=\"background:#D8DFDA;color:#111;border-radius:10px;padding:10px;cursor:pointer\""
                + " data-toggle=\"ovsug\">" + Tpl.bot("width:34px") + "<div><b>Saran penyelesaian dari AI</b><div class=\"sm\""
                + " style=\"color:#444\">Bandingkan kondisi awal dan kini untuk melihat solusi</div></div></div>"
                + "<div class=\"ov\" id=\"ovsug\" hidden><div class=\"sh\"><h3>Saran penyelesaian dari AI</h3>" + compare
                + "<ol style=\"padding-left:18px;line-height:1.6\">" + steps + "</ol><div class=\"sm\">Saran ini bersifat bantuan;"
                + " keputusan akhir tetap oleh admin.</div><button class=\"btn bo bw\" style=\"margin-top:10px\" data-toggle=\"ovsug\">Tutup"
                + "</button></div></div><div class=\"sm\" style=\"margin:12px 0\">Pembaruan akan dikirim lewat notifikasi, mohon cek secara"
                + " berkala.</div><div class=\"c\"><button class=\"btn bb\"" + go("notifications") + ">Lihat notifikasi</button></div></div>";
    }
}
