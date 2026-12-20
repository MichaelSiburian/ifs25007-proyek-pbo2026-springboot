package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.usecase.ChatUseCase.Conversation;
import java.time.LocalDate;
import java.util.List;

/** Markup halaman Pesan (R.chat, cli, thr, bub pada index.html prototipe). */
final class TplChat {

    private TplChat() {
    }

    private static String preview(ChatMessage m) {
        return switch (m.kind()) {
            case IMAGE -> m.text() == null ? "Foto" : "Foto: " + m.text();
            case FILE -> "Dokumen: " + m.attachmentName();
            case QR -> "QR Code";
            case OK -> "Permintaan diterima";
            default -> m.text() == null ? "Pesan" : m.text();
        };
    }

    private static String ctime(ChatMessage m, LocalDate today) {
        LocalDate d = m.sentAt().toLocalDate();
        if (d.equals(today)) {
            return Formatters.time(m.sentAt().toLocalTime());
        }
        return d.equals(today.minusDays(1)) ? "Kemarin" : Formatters.date(d);
    }

    private static String list(List<Conversation> cs, Integer openId, LocalDate today) {
        StringBuilder b = new StringBuilder();
        for (Conversation c : cs) {
            b.append("<div class=\"li").append(c.other().id().equals(openId) ? " on" : "").append("\"")
                    .append(go("chat/" + c.other().id())).append(">").append(Tpl.av(c.other(), 48))
                    .append("<div style=\"flex:1;min-width:0\"><b>").append(esc(c.other().name()))
                    .append("</b><div class=\"sm\" style=\"white-space:nowrap;overflow:hidden;text-overflow:ellipsis\">")
                    .append(esc(preview(c.last()))).append("</div></div><div class=\"clt\"><small>")
                    .append(ctime(c.last(), today)).append("</small>")
                    .append(c.unread() > 0 ? "<span class=\"pill pg\" style=\"background:#2e9b3f;color:#fff;border-radius:10px\">"
                            + c.unread() + "</span>" : "")
                    .append("</div></div>");
        }
        return cs.isEmpty() ? "<div class=\"sm c\" style=\"padding:20px\">Tidak ada percakapan.</div>" : b.toString();
    }

    private static String icon(String name) {
        return Icons.file(name, 24);
    }

    private static String bubble(ChatMessage m, Integer me) {
        boolean mine = m.senderId().equals(me);
        String c = "bub" + (mine ? " me" : "");
        String tk = mine ? "<span class=\"tk" + (m.read() ? " rd" : "") + "\" title=\"" + (m.read() ? "Dibaca" : "Terkirim")
                + "\">" + (m.read() ? Icons.i("check-check", 14) : Icons.i("check", 14)) + "</span>" : "";
        String t = "<small>" + Formatters.time(m.sentAt().toLocalTime()) + tk + "</small>";
        String cap = m.text() != null && (m.kind().name().equals("IMAGE") || m.kind().name().equals("FILE"))
                ? "<div class=\"cap\">" + esc(m.text()).replace("\n", "<br>") + "</div>" : "";
        return switch (m.kind()) {
            case QR -> "<div class=\"" + c + "\" style=\"padding:8px\">QR Code" + t + "</div>";
            case OK -> "<div class=\"" + c + "\" style=\"text-align:center;font-weight:700;color:var(--okt)\"><div"
                    + " style=\"font-size:44px\">" + Icons.i("circle-check", 44) + "</div>Permintaan sukses diterima!" + t + "</div>";
            case IMAGE -> "<div class=\"" + c + "\" style=\"padding:6px;max-width:260px\"><a href=\""
                    + esc(m.attachmentPath()) + "\" target=\"_blank\" rel=\"noopener\"><img class=\"cimg\" src=\""
                    + esc(m.attachmentPath()) + "\" alt=\"Foto terkirim\"></a>" + cap + t + "</div>";
            case FILE -> "<div class=\"" + c + "\" style=\"max-width:300px\"><a class=\"fdoc\" href=\""
                    + esc(m.attachmentPath()) + "\" download=\"" + esc(m.attachmentName()) + "\"><span class=\"fi\">"
                    + icon(m.attachmentName()) + "</span><span style=\"min-width:0\"><b>" + esc(m.attachmentName())
                    + "</b><small>ketuk untuk unduh</small></span><span class=\"fdl\">" + Icons.i("download", 18) + "</span></a>" + cap + t + "</div>";
            default -> "<div class=\"" + c + "\">" + esc(m.text() == null ? "" : m.text()).replace("\n", "<br>") + t + "</div>";
        };
    }

    private static String thread(User other, List<ChatMessage> msgs, Integer me) {
        StringBuilder b = new StringBuilder();
        LocalDate last = null;
        for (ChatMessage m : msgs) {
            LocalDate d = m.sentAt().toLocalDate();
            if (!d.equals(last)) {
                b.append("<div class=\"dsep\"><span>").append(Formatters.date(d)).append("</span></div>");
                last = d;
            }
            b.append(bubble(m, me));
        }
        if (msgs.isEmpty()) {
            b.append("<div class=\"c sm\" style=\"padding:20px\">Belum ada pesan. Mulai percakapan dengan menyapa.</div>");
        }
        return "<div class=\"row\" style=\"padding:10px 14px;border-bottom:1px solid var(--ln)\"><a class=\"bk mo\""
                + go("chat") + " style=\"color:var(--tx)\">" + Icons.i("arrow-left", 20) + "</a>" + Tpl.av(other, 44) + "<div style=\"flex:1;min-width:0\">"
                + "<b style=\"font-size:16px;display:block\">" + esc(other.name()) + "</b><div class=\"sm\">"
                + esc(other.prodi() == null ? "" : other.prodi()) + "</div></div><a class=\"bk\"" + act("call", "video")
                + ">" + Icons.i("video", 20) + "</a><a class=\"bk\"" + act("call", "suara") + ">" + Icons.i("phone", 20) + "</a></div><div class=\"msgs\" id=\"cm\">" + b
                + "</div><div class=\"ov\" id=\"ovatt\" hidden><div class=\"sh\"><h3>Kirim lampiran</h3><div class=\"attg\">"
                + "<label class=\"btn bo\" data-toggle=\"ovatt\">" + Icons.i("camera") + " Kamera<input type=\"file\" accept=\"image/*\""
                + " capture=\"environment\" data-file=\"att:img\" data-shrink hidden></label>"
                + "<label class=\"btn bo\" data-toggle=\"ovatt\">" + Icons.i("image") + " Foto dari galeri<input type=\"file\" accept=\"image/*\""
                + " data-file=\"att:img\" data-shrink hidden></label>"
                + "<label class=\"btn bo\" data-toggle=\"ovatt\">" + Icons.i("file") + " Dokumen (PDF, Word, Excel, dll.)<input type=\"file\""
                + " accept=\".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.csv\" data-file=\"att:doc\" hidden></label>"
                + "</div></div></div><div class=\"row\" style=\"padding:10px 14px;border-top:1px solid var(--ln)\" data-scope>"
                + "<button class=\"btn bo cat\" aria-label=\"Lampirkan foto atau dokumen\" data-toggle=\"ovatt\">" + Icons.i("paperclip", 20) + "</button>"
                + "<label class=\"btn bo cat\" aria-label=\"Ambil foto dengan kamera\">" + Icons.i("camera", 20) + "<input type=\"file\" accept=\"image/*\""
                + " capture=\"environment\" data-file=\"att:img\" data-shrink hidden></label>"
                + "<input class=\"in\" name=\"msg\" id=\"ci\" placeholder=\"Tulis pesan...\" style=\"border-radius:20px\""
                + " data-enter=\"send\" data-arg=\"" + other.id() + "\"><button class=\"btn\" style=\"border-radius:50%;"
                + "width:42px;height:42px;padding:0\" aria-label=\"Kirim\"" + act("send", String.valueOf(other.id()))
                + ">" + Icons.i("send", 18) + "</button></div>";
    }

    /** Halaman Pesan: daftar percakapan di kiri dan percakapan terbuka di kanan (other boleh null). */
    static String page(List<Conversation> cs, User other, List<ChatMessage> msgs, Integer me, LocalDate today) {
        return "<h1 class=\"sr-only\">Pesan</h1><div class=\"cd chat" + (other != null ? " has" : "") + "\"><div class=\"lst\"><div style=\"padding:14px\">"
                + "<h2>Pesan</h2><input class=\"in\" style=\"margin-top:10px\" placeholder=\"Cari percakapan...\""
                + " data-filter=\"cl\"></div><div class=\"sm\" style=\"padding:0 14px\">SEMUA PERCAKAPAN</div><div id=\"cl\">"
                + list(cs, other == null ? null : other.id(), today) + "</div></div><div class=\"thr\">"
                + (other == null ? "<div class=\"c sm\" style=\"margin:auto;font-size:15px\">" + Icons.i("message", 36) + "<br>Pilih percakapan untuk mulai"
                        + " mengobrol.</div>" : thread(other, msgs, me)) + "</div></div>";
    }
}
