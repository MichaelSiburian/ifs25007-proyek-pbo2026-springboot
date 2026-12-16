package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.hd;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.CheckPhase;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionCheck;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionLevel;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.usecase.LoanCodes;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.LoanView;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.ScanMode;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/**
 * Markup halaman transaksi (formulir pinjam, status, QR, pindai, cek kondisi, selesai) yang disalin dari
 * fungsi R.borrow, R.status, R.ret, R.scan, R.cond, dan R.done pada index.html prototipe.
 */
final class Tpl2 {

    private Tpl2() {
    }

    /** Lingkaran centang hijau (CHK) dari prototipe. */
    static String chk(int s) {
        return "<svg width=\"" + s + "\" height=\"" + s + "\" viewBox=\"0 0 64 64\"><defs><linearGradient id=\"gg\""
                + " x1=\"0\" y1=\"0\" x2=\"1\" y2=\"1\"><stop stop-color=\"#6EE7A0\"/><stop offset=\"1\""
                + " stop-color=\"#4F725D\"/></linearGradient></defs><circle cx=\"32\" cy=\"34\" r=\"28\" fill=\"url(#gg)\"/>"
                + "<path d=\"M17 33l11 11 22-26\" fill=\"none\" stroke=\"#fff\" stroke-width=\"6\" stroke-linecap=\"round\""
                + " stroke-linejoin=\"round\"/></svg>";
    }

    /** Kotak QR putih seperti fungsi QR() prototipe; gambar PNG dari ZXing disisipkan sebagai data URI. */
    static String qr(byte[] png, int size) {
        String img = png == null || png.length == 0 ? "<div class=\"sm\">QR tidak tersedia</div>"
                : "<img alt=\"QR Code\" style=\"width:100%;height:100%;image-rendering:pixelated\" src=\"data:image/png;base64,"
                        + Base64.getEncoder().encodeToString(png) + "\">";
        return "<div style=\"width:" + size + "px;height:" + size + "px;background:#fff;padding:4px;border-radius:8px;"
                + "margin:auto\">" + img + "</div>";
    }

    /** Thumbnail barang (thumb(i,h)). */
    static String thumb(Item i, int h) {
        return Tpl.ph(i, h);
    }

    /** Slot foto prototipe (slots(k,n)); setiap slot mengunggah lewat HtmlPage.upload. */
    static String slots(String key, int n) {
        StringBuilder b = new StringBuilder("<div class=\"row\">");
        for (int i = 0; i < n; i++) {
            b.append("<div class=\"slot\" data-slot=\"").append(key).append(':').append(i).append("\">").append(Icons.i("image", 28)).append("</div>");
        }
        return b.append("</div>").toString();
    }

    static String options(List<String> values, String selected) {
        StringBuilder b = new StringBuilder();
        for (String v : values) {
            b.append("<option").append(v.equals(selected) ? " selected" : "").append(">").append(esc(v)).append("</option>");
        }
        return b.toString();
    }

    // ------------------------------------------------------------------ formulir pinjam (R.borrow)

    static String borrow(Item i, User owner, User me, List<String> prodi, List<String> angkatan, LocalDate today) {
        boolean gift = i.isGift();
        String t = today.toString();
        return hd(gift ? "Permintaan barang" : "Formulir Peminjaman", "")
                + "<div class=\"g2 rs\" style=\"grid-template-columns:300px 1fr;align-items:start\"><div class=\"cd\">"
                + thumb(i, 200) + "<h3 style=\"margin-top:10px\">" + esc(i.name()) + "</h3><div class=\"sm\">Pemilik: "
                + esc(owner == null ? "-" : owner.name()) + "<br>Item ID: " + LoanCodes.itemCode(i) + "<br>Maksimal "
                + i.maxDays() + " hari</div></div><div class=\"cd\" data-scope>"
                + "<div class=\"sm\" style=\"font-size:14px\">Lengkapi informasi berikut untuk mengajukan "
                + (gift ? "permintaan" : "peminjaman") + " barang.</div>"
                + "<label class=\"l\">Barang yang dipinjam</label><input class=\"in\" readonly value=\"" + esc(i.name()) + "\">"
                + "<div class=\"g2\"><div><label class=\"l\">Nama Lengkap<i>*</i></label><input class=\"in\" name=\"name\""
                + " value=\"" + esc(me.fullName()) + "\"></div><div><label class=\"l\">NIM<i>*</i></label><input"
                + " class=\"in\" name=\"nim\" value=\"" + esc(me.nim()) + "\"></div><div><label class=\"l\">Program"
                + " Studi<i>*</i></label><select class=\"in\" name=\"prodi\">" + options(prodi, me.prodi())
                + "</select></div><div><label class=\"l\">Angkatan<i>*</i></label><select class=\"in\" name=\"angkatan\">"
                + options(angkatan, me.angkatan()) + "</select></div></div>"
                + "<label class=\"l\">Nomor WhatsApp<i>*</i></label><input class=\"in\" name=\"wa\" value=\""
                + esc(me.whatsapp()) + "\" placeholder=\"Contoh: 08xxxxxxxxxx\">"
                + "<label class=\"l\">" + Icons.i("calendar") + " Pilih Durasi Peminjaman<i>*</i></label><div class=\"g2\"><div><div class=\"sm\">"
                + "Mulai</div><input class=\"in\" type=\"date\" name=\"start\" min=\"" + t + "\" value=\"" + t + "\"></div>"
                + "<div><div class=\"sm\">Selesai</div><input class=\"in\" type=\"date\" name=\"end\" min=\"" + t + "\">"
                + "</div></div><div class=\"er\" id=\"berr\"></div><div class=\"row\"><button class=\"btn bb\""
                + act("submit", i.id()) + ">Konfirmasi</button><button class=\"btn br\"" + act("back", "")
                + ">Batal</button></div></div></div>";
    }

    // ------------------------------------------------------------------ status transaksi

    private static String card(String inner) {
        return "<div class=\"cd c\" style=\"max-width:520px;margin:0 auto\">" + inner + "</div>";
    }

    private static String itemRow(Item i, String sub) {
        return "<div class=\"cd row\" style=\"text-align:left;background:var(--in)\"><div style=\"width:84px;flex:none\">"
                + thumb(i, 70) + "</div><div><b>" + esc(i.name()) + "</b><div class=\"sm\">Item ID: "
                + LoanCodes.itemCode(i) + "<br>" + sub + "</div></div></div>";
    }

    private static String period(Loan l) {
        return l.startDate() == null ? "" : Formatters.date(l.startDate()) + " – " + Formatters.date(l.endDate());
    }

    /** Kode QR untuk diketik pemilik bila kameranya bermasalah; hanya tampil di layar peminjam. */
    private static String codeLine(String code) {
        return code == null ? "" : "<div style=\"font-weight:700;margin-top:14px;font-size:18px;letter-spacing:2px\">Kode: "
                + esc(code) + "</div><div class=\"sm\" style=\"max-width:340px;margin:4px auto 0\">Bila kamera pemilik"
                + " tidak bisa memindai, bacakan kode ini kepadanya.</div>";
    }

    private static String activityBtn(String cls) {
        return "<button class=\"btn " + cls + "\"" + go("activity") + ">Lihat aktivitas</button>";
    }

    private static String chatLink(Loan l, boolean owner) {
        return "<button class=\"btn bo bs\"" + go("chat/" + (owner ? l.borrowerId() : l.ownerId())) + ">" + Icons.i("message") + " Chat "
                + (owner ? "peminjam" : "pemilik") + "</button>";
    }

    private static String condLink(CheckPhase ph, String text) {
        return "<a" + act("cond", ph.name()) + " style=\"font-weight:600;cursor:pointer\">" + text + "</a>";
    }

    /**
     * Halaman utama transaksi. Tampilan mengikuti status: menunggu/disetujui = R.status, sedang dipinjam
     * (peminjam) = R.ret, selesai atau baru diserahkan = R.done.
     */
    static String loan(LoanView v, User me, Integer daysLeft, byte[] qrPng, String qrCode, boolean justPicked) {
        Loan l = v.loan();
        Item i = v.item();
        boolean owner = l.ownerId().equals(me.id());
        boolean borrower = l.borrowerId().equals(me.id());
        LoanStatus st = l.status();
        if (st == LoanStatus.SELESAI || justPicked) {
            return done(v, owner, borrower, justPicked && st != LoanStatus.SELESAI);
        }
        if (st == LoanStatus.SEDANG_DIPINJAM) {
            return borrower ? giveBack(v, daysLeft, qrPng, qrCode) : ownerWaitingReturn(v, daysLeft);
        }
        boolean waiting = st == LoanStatus.MENUNGGU_PERSETUJUAN;
        boolean approved = st == LoanStatus.DISETUJUI;
        String icon = approved ? Icons.i("circle-check", 70)
                : (st == LoanStatus.DITOLAK || st == LoanStatus.DIBATALKAN) ? Icons.i("circle-x", 70) : Icons.i("clock", 70);
        String title = waiting ? (owner ? "Permintaan Masuk" : "Permintaan Terkirim!")
                : approved ? "Permintaan Disetujui!" : st.label();
        StringBuilder b = new StringBuilder();
        b.append("<div style=\"font-size:70px;line-height:1\">").append(icon).append("</div>")
                .append("<h2 style=\"color:var(--sk);margin:8px 0 4px\">").append(title).append("</h2>")
                .append("<div class=\"sm\">").append(esc(i.name())).append(" · ").append(period(l)).append("</div>");
        if (waiting && owner) {
            b.append("<div class=\"sm\" style=\"margin-top:10px\">Peminjam: <b>").append(esc(v.borrower().name()))
                    .append("</b></div><div class=\"row\" style=\"justify-content:center;margin-top:18px;flex-wrap:wrap\">")
                    .append("<button class=\"btn bb bs\"").append(act("approve", "")).append(">Setujui</button>")
                    .append("<button class=\"btn br bs\"").append(act("reject", ""))
                    .append(" data-confirm=\"Tolak permintaan ini?\">Tolak</button></div>");
        } else if (waiting) {
            b.append("<div class=\"sm\" style=\"margin-top:14px\">Menunggu persetujuan pemilik. QR serah-terima muncul"
                    + " di sini setelah disetujui.</div><div class=\"row\" style=\"justify-content:center;margin-top:18px\">")
                    .append("<button class=\"btn br bs\"").append(act("cancel", ""))
                    .append(" data-confirm=\"Batalkan permintaan ini?\">Batalkan</button></div>");
        } else if (approved) {
            if (borrower) {
                b.append("<div style=\"margin:24px 0 10px;font-weight:500\">Tunjukkan QR Code ini kepada Pemilik barang</div>")
                        .append(qr(qrPng, 210))
                        .append(codeLine(qrCode));
            } else {
                b.append("<div style=\"margin:24px 0 10px;font-weight:500\">QR Code ditampilkan di layar peminjam."
                        + " Pindai saat menyerahkan barang.</div>");
            }
            b.append("<div style=\"margin:12px 0;font-weight:600\">Item ID: ").append(LoanCodes.itemCode(i))
                    .append("</div><div class=\"sm\" style=\"max-width:380px;margin:auto\">Warning: Sebelum Scan harap cek"
                            + " dan dokumentasikan kondisi barang terlebih dahulu. ")
                    .append(condLink(CheckPhase.OUT, "klik disini"))
                    .append("</div><div class=\"row\" style=\"justify-content:center;margin-top:18px;flex-wrap:wrap\">");
            if (owner) {
                b.append("<button class=\"btn bo\"").append(act("scan", "PICKUP"))
                        .append("><img src=\"/icons/qris.png\" alt=\"\" style=\"height:22px;border-radius:3px\"> Buka pemindai</button>");
            }
            if (borrower) {
                b.append("<button class=\"btn br bs\"").append(act("cancel", ""))
                        .append(" data-confirm=\"Batalkan permintaan ini?\">Batalkan</button>");
            }
            b.append("</div>");
        }
        b.append("<div class=\"row\" style=\"justify-content:center;margin-top:20px;flex-wrap:wrap\">")
                .append(activityBtn("bo")).append(chatLink(l, owner)).append("</div>");
        return hd("Status permintaan", "") + card(b.toString());
    }

    /** R.ret: QR pengembalian di layar peminjam. */
    private static String giveBack(LoanView v, Integer daysLeft, byte[] qrPng, String qrCode) {
        Loan l = v.loan();
        return hd("Kembalikan barang", "") + card("<div class=\"sm\">" + esc(v.item().name()) + " · " + period(l)
                + (daysLeft == null ? "" : " " + Tpl.ltm(daysLeft)) + "</div><div style=\"margin-top:10px\">"
                + qr(qrPng, 220) + "</div>" + codeLine(qrCode) + "<div class=\"sm\" style=\"margin:16px 0;font-size:13px\">Pemilik akan"
                + " memindai QR ini untuk mengonfirmasi bahwa barang sudah kembali ke tangannya.</div>"
                + "<div style=\"display:inline-block;background:#fdf03a;color:#111;padding:6px 12px;font-weight:600\">"
                + "Menunggu pemilik memindai</div><div style=\"margin-top:18px\">"
                + condLink(CheckPhase.IN, "Cek &amp; dokumentasikan kondisi barang saat dikembalikan")
                + "</div><div class=\"row\" style=\"justify-content:center;margin-top:18px;flex-wrap:wrap\">"
                + activityBtn("bo") + chatLink(l, false) + "</div>");
    }

    /** Pemilik menunggu barang kembali: kartu status ala R.status dengan tombol pemindai pengembalian. */
    private static String ownerWaitingReturn(LoanView v, Integer daysLeft) {
        Loan l = v.loan();
        return hd("Status permintaan", "") + card("<div style=\"font-size:70px;line-height:1\">" + Icons.i("clock", 70) + "</div>"
                + "<h2 style=\"color:var(--sk);margin:8px 0 4px\">Sedang dipinjam</h2><div class=\"sm\">"
                + esc(v.item().name()) + " · " + period(l) + "</div><div class=\"sm\" style=\"margin-top:8px\">Peminjam: <b>"
                + esc(v.borrower().name()) + "</b> " + (daysLeft == null ? "" : Tpl.ltm(daysLeft)) + "</div>"
                + "<div class=\"sm\" style=\"max-width:380px;margin:16px auto 0\">Saat barang dikembalikan, pindai QR"
                + " pengembalian di layar peminjam. " + condLink(CheckPhase.IN, "Cek kondisi barang") + "</div>"
                + "<div class=\"row\" style=\"justify-content:center;margin-top:18px;flex-wrap:wrap\"><button class=\"btn bo\""
                + act("scan", "RETURN") + "><img src=\"/icons/qris.png\" alt=\"\" style=\"height:22px;border-radius:3px\">"
                + " Buka pemindai</button></div><div class=\"row\" style=\"justify-content:center;margin-top:20px;"
                + "flex-wrap:wrap\">" + activityBtn("bo") + chatLink(l, true) + "</div>");
    }

    /** R.done: ringkasan setelah serah-terima/pengembalian, ditambah rating dan laporan. */
    private static String done(LoanView v, boolean owner, boolean borrower, boolean pickupOnly) {
        Loan l = v.loan();
        Item i = v.item();
        boolean gift = i.isGift();
        boolean ret = !pickupOnly && !gift;
        String o = v.owner().firstName() + "(pemilik)";
        String br = v.borrower().firstName() + "(peminjam)";
        String[][] rows = ret
                ? new String[][] {{"Dipindai oleh", o}, {"Dikembalikan oleh", br}, {"Tepat waktu?", l.late() ? "Tidak" : "Ya"}}
                : new String[][] {{"Diserahkan oleh", o}, {"Diterima oleh", br},
                    gift ? new String[] {"Jenis", "Pemberian · tidak dikembalikan"}
                            : new String[] {"Batas kembali", l.endDate() == null ? "-" : Formatters.date(l.endDate())}};
        String when = ret ? "Dikembalikan " + Formatters.date(l.returnedDate()) + " " + Formatters.time(l.returnedTime())
                : "Diambil " + (l.startDate() == null ? "" : Formatters.date(l.startDate())) + " "
                        + Formatters.time(l.pickedTime());
        StringBuilder rs = new StringBuilder();
        for (int n = 0; n < rows.length; n++) {
            rs.append("<div class=\"row\" style=\"justify-content:space-between;margin-bottom:8px;font-size:16px\"><span>")
                    .append(rows[n][0]).append("</span><b style=\"").append(n == 2 ? "color:var(--b)" : "").append("\">")
                    .append(esc(rows[n][1])).append("</b></div>");
        }
        String note = ret ? "Poin akan dikirimkan langsung pada skor kontribusi pemilik"
                : gift ? "Barang ini diberikan, tidak perlu dikembalikan."
                        : "Jangan lupa kembalikan barang sebelum batas waktu.";
        StringBuilder b = new StringBuilder(chk(90));
        b.append("<h2 style=\"color:var(--sk);margin:8px 0 18px\">")
                .append(ret ? "Barang sudah kembali" : "Barang sudah diterima").append("</h2>")
                .append(itemRow(i, when)).append("<div style=\"margin:20px 6px\">").append(rs).append("</div>")
                .append("<div class=\"sm\">").append(note).append("</div>");
        if (l.status() == LoanStatus.SELESAI) {
            if (v.ratedByBorrower()) {
                b.append("<div style=\"margin-top:16px;font-weight:600\">Rating peminjam: ")
                        .append(Formatters.stars(v.rating().stars())).append("</div>");
            } else if (borrower) {
                b.append("<div data-scope style=\"margin-top:18px\"><label class=\"l\" style=\"margin-top:0\">Beri rating"
                        + " untuk pemilik</label><input type=\"hidden\" name=\"stars\" value=\"5\"><div class=\"row\""
                        + " style=\"justify-content:center;flex-wrap:wrap\">");
                for (int s = 5; s >= 1; s--) {
                    b.append("<span class=\"chip").append(s == 5 ? " on" : "").append("\" data-pv=\"stars\" data-val=\"")
                            .append(s).append("\">").append(Formatters.stars(s)).append("</span>");
                }
                b.append("</div><button class=\"btn bo bs\" style=\"margin-top:10px\"").append(act("rate", ""))
                        .append(">Kirim rating</button></div>");
            }
        }
        b.append("<div class=\"row\" style=\"justify-content:center;margin-top:18px;flex-wrap:wrap\">")
                .append(activityBtn("bb"));
        if (l.status() == LoanStatus.SELESAI && (owner || borrower)) {
            b.append("<button class=\"btn bo bs\"").append(go("report")).append(">").append(Icons.i("flag")).append(" Laporkan masalah</button>");
        }
        b.append("</div>");
        return hd("Kembali", "") + card(b.toString());
    }

    /** R.scan: pemindai pemilik; kode bisa diketik atau diisi simulasi pada mode demo. */
    static String scan(LoanView v, ScanMode mode, String demoCode, boolean demo) {
        Item i = v.item();
        boolean ret = mode == ScanMode.RETURN;
        return hd(ret ? "Scan pengembalian" : "Scan pengambilan", "") + card("<b style=\"font-size:16px\">Arahkan kamera"
                + " ke QR Code dari peminjam</b><div data-scan-wrap><div style=\"width:260px;height:260px;background:#333;"
                + "margin:18px auto 10px;position:relative;overflow:hidden;border-radius:6px\"><video data-scan-video"
                + " playsinline muted style=\"position:absolute;inset:0;width:100%;height:100%;object-fit:cover;"
                + "display:none\"></video><svg width=\"260\" height=\"260\" viewBox=\"0 0 240 240\" style=\"position:"
                + "absolute;inset:0\"><g fill=\"none\" stroke=\"#4F725D\" stroke-width=\"4\" stroke-linecap=\"round\"><path"
                + " d=\"M8 40V12a4 4 0 014-4h28M200 8h28a4 4 0 014 4v28M8 200v28a4 4 0 004 4h28M200 232h28a4 4 0 004-4v-28\"/>"
                + "</g></svg><i style=\"position:absolute;left:26px;right:26px;height:3px;background:#4F725D;animation:sc"
                + " 2.4s ease-in-out infinite\"></i></div><div class=\"sm\" data-scan-status style=\"min-height:20px\">"
                + "Tekan tombol di bawah untuk menyalakan kamera.</div><button class=\"btn bo\" data-scan-start"
                + " style=\"margin-top:8px\">Nyalakan kamera</button>"
                + itemRow(i, (ret ? "Pengembalian" : "Serah-terima") + " · " + esc(v.borrower().name()) + " → "
                        + esc(v.owner().name()))
                + "<div class=\"sm\" style=\"margin:12px 0\">QR yang dipindai harus cocok dengan pinjaman ini. Kamera tidak"
                + " jalan? Ketik kode yang tertera di layar peminjam.</div>"
                + "<div data-scope><div class=\"row\"><input class=\"in\" name=\"code\" data-enter=\"confirm\""
                + " data-arg=\"" + mode.name() + "\" placeholder=\"Kode QR (contoh: K7QWM-4TX2E)\" autocomplete=\"off\">"
                + (demo && demoCode != null ? "<button class=\"btn bo\" data-fill=\"code\" data-val=\"" + esc(demoCode)
                        + "\">Pindai (simulasi)</button>" : "")
                + "</div><div class=\"er\" id=\"ser\"></div><button class=\"btn bb\" style=\"margin-top:12px;line-height:1.2\""
                + act("confirm", mode.name()) + ">Konfirmasi barang " + (ret ? "kembali" : "diterima") + "</button></div></div>"
                + "<div style=\"margin-top:14px\"><a" + act("main", "") + " style=\"cursor:pointer\">Batal</a></div>");
    }

    /** R.cond: pemeriksaan kondisi dengan 3 slot foto, pilihan kondisi, dan catatan. */
    static String cond(LoanView v, CheckPhase ph, Optional<ConditionCheck> existing) {
        Item i = v.item();
        StringBuilder levels = new StringBuilder();
        String cur = existing.map(c -> c.level().name()).orElse("");
        for (ConditionLevel k : ConditionLevel.values()) {
            levels.append("<button class=\"chip").append(k.name().equals(cur) ? " on" : "")
                    .append("\" style=\"flex:1\" data-pv=\"level\" data-val=\"").append(k.name()).append("\">")
                    .append(k.label()).append("</button>");
        }
        String saved = existing.map(c -> "<div class=\"sm\" style=\"margin-bottom:8px\">Tersimpan sebelumnya: <b>"
                + c.level().label() + "</b> · " + c.photos().size() + " foto. Simpan lagi untuk memperbarui.</div>")
                .orElse("");
        return hd("Cek kondisi barang", "") + "<div style=\"max-width:620px\"><div class=\"cd row\">"
                + thumb(i, 70).replaceFirst("class=\"ph\" style=\"[^\"]*\"", "class=\"ph\" style=\"width:90px;flex:none\"")
                + "<div><b style=\"font-size:17px\">" + esc(i.name()) + "</b><div class=\"sm\">Item ID: "
                + LoanCodes.itemCode(i) + "<br>Metode: " + (i.isGift() ? "Pemberian" : "Peminjaman") + "</div></div></div>"
                + "<div class=\"row\" style=\"margin:14px 0\"><span class=\"chip" + (ph == CheckPhase.OUT ? " on" : "") + "\""
                + act("cond", "OUT") + ">Saat diambil</span><span class=\"chip" + (ph == CheckPhase.IN ? " on" : "") + "\""
                + act("cond", "IN") + ">Saat dikembalikan</span></div><div class=\"cd\" data-scope>" + saved
                + "<label class=\"l\" style=\"margin-top:0\">Foto kondisi<i>*</i></label>" + slots("cp", 3)
                + "<div class=\"sm\" style=\"margin:8px 0\">Ket: minimal 2 foto</div><div class=\"row\" style=\"background:"
                + "#D8DFDA;color:#111;border-radius:10px;padding:8px 12px;font-weight:600\">" + Icons.i("bulb") + " Foto saat dikembalikan"
                + " dibandingkan otomatis dengan foto awal oleh AI.</div><label class=\"l\">Kondisi barang<i>*</i></label>"
                + "<input type=\"hidden\" name=\"level\" value=\"" + cur + "\"><div class=\"row\">" + levels + "</div>"
                + "<label class=\"l\">Catatan</label><input class=\"in\" name=\"note\" placeholder=\"Opsional\" value=\""
                + esc(existing.map(ConditionCheck::note).orElse("")) + "\"><div class=\"er\" id=\"cer\"></div>"
                + "<div class=\"row\"><button class=\"btn bb\"" + act("saveCond", ph.name())
                + ">Simpan pemeriksaan</button><button class=\"btn bo\"" + act("main", "") + ">Kembali</button></div>"
                + "</div></div>";
    }
}
