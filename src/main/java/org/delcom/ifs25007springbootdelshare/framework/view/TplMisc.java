package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.hd;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionLog;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionTag;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.entity.UserNotification;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase.ScoreSummary;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase.SummaryDocument;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase.ProfileStats;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/** Markup Dampak, Skor, Aturan, Ringkasan, Profil, Informasi pribadi, Pengaturan, dan Notifikasi (index.html). */
final class TplMisc {

    private TplMisc() {
    }

    // ------------------------------------------------------------------ Dampak (R.impact)

    private static String ic(String k, String t, String body) {
        return "<div class=\"cd row\" style=\"align-items:flex-start;gap:14px\"><img src=\"/icons/impact/" + k
                + ".jpg\" alt=\"\" style=\"width:72px;height:72px;object-fit:cover;border-radius:10px;flex:none\"><div>"
                + "<h3 style=\"color:var(--gd);font-size:17px;margin-bottom:4px\">" + t
                + "</h3><div class=\"sm\" style=\"font-size:14px;color:var(--tx)\">" + body + "</div></div></div>";
    }

    static String impact() {
        return hd("Dampak DelShare", "") + "<div class=\"grid\" style=\"grid-template-columns:repeat(auto-fill,minmax(min(100%,420px),1fr))\">"
                + ic("i1", "Berbagi Hari Ini, Berdampak untuk Nanti.", "DelShare mendorong pemanfaatan barang yang masih layak"
                        + " melalui pemberian, peminjaman, dan pertukaran untuk membangun kebiasaan konsumsi yang lebih bertanggung jawab.")
                + ic("i2", "Mengapa DelShare Hadir?", "<b>Berawal dari Sebuah Pengalaman</b><br>Dari pengalaman sepeda yang dirusak saat"
                        + " saya sedang IB, saya menyadari pentingnya tanggung jawab terhadap barang milik pribadi. Dari situ, lahirlah ide"
                        + " DelShare - sebuah platform untuk berbagi, meminjam, dan bertukar barang, sekaligus membangun budaya saling"
                        + " membantu di lingkungan kampus.")
                + ic("i3", "Tujuan DelShare", "<ul style=\"margin:0;padding-left:18px\"><li>Memperpanjang masa guna barang.</li><li>Membantu"
                        + " mahasiswa memenuhi kebutuhan.</li><li>Membuat kontribusi sosial lebih terlihat dan dapat diverifikasi.</li>"
                        + "<li>Membangun budaya saling membantu dan bertanggung jawab.</li></ul>")
                + ic("i4", "Hubungan dengan SDG 12", "<b>Konsumsi dan Produksi yang Bertanggung Jawab</b><br>DelShare mendukung penggunaan"
                        + " barang secara bijak dengan mendorong pemberian, peminjaman, dan pertukaran sehingga barang yang masih layak dapat"
                        + " dimanfaatkan lebih lama.")
                + ic("i5", "Kontribusi yang Bermakna", "<b>Dampak Bukan Tentang Kekayaan</b><br>Kontribusi tidak semata-mata diukur dari harga"
                        + " atau jumlah barang yang diberikan. Membantu memenuhi kebutuhan, menjaga kepercayaan, dan bertanggung jawab juga"
                        + " merupakan bentuk kontribusi.")
                + ic("i6", "Mulai dari Hal Sederhana", "Setiap barang yang dibagikan, dipinjamkan, atau ditukar dengan bertanggung jawab"
                        + " membuka kesempatan untuk membantu sesama.<div style=\"font-family:cursive;font-style:italic;font-weight:700;"
                        + "text-decoration:underline #A92717;margin-top:6px\">Kecil Aksinya, Nyata Manfaatnya.</div>")
                + "</div><div class=\"cd dtk\"><img src=\"/icons/impact/i7.jpg\" alt=\"\" style=\"width:88px;height:88px;object-fit:cover;"
                + "border-radius:16px;display:block;margin:0 auto 12px\"><h3 style=\"color:var(--gd);font-size:20px;margin-bottom:6px\">Tahukah"
                + " kamu?</h3><div style=\"font-size:15px;max-width:460px;margin:0 auto\">Barang yang tidak lagi kamu butuhkan, bisa menjadi"
                + " barang yang sangat berarti bagi orang lain.</div></div>";
    }

    // ------------------------------------------------------------------ Skor kontribusi (R.score)

    static String score(ScoreSummary s) {
        StringBuilder rows = new StringBuilder();
        LocalDate today = LocalDate.now();
        for (ContributionLog l : s.recent()) {
            String tag = l.tag() == ContributionTag.KE_N_KALI ? String.format(l.tag().label(), l.sequence()) : l.tag().label();
            String th = l.itemImage() != null ? "<img src=\"" + esc(l.itemImage()) + "\" alt=\"\">" : Icons.i("package", 30);
            rows.append("<div class=\"cd row\" style=\"margin-bottom:10px\"><div style=\"width:64px;height:60px;border-radius:8px;"
                    + "overflow:hidden;flex:none\"><div class=\"ph\" style=\"height:60px;font-size:30px\">").append(th)
                    .append("</div></div><div style=\"flex:1\"><b>").append(esc(l.itemName())).append("</b><div>Ke ")
                    .append(esc(l.borrowerName())).append(" - ").append(Formatters.dayLabel(l.date(), today))
                    .append("</div><span class=\"pill ").append(l.points() > 0 ? "pg" : "pb").append("\">").append(esc(tag))
                    .append("</span></div><b style=\"font-size:20px\">+").append(l.points()).append("</b></div>");
        }
        if (s.recent().isEmpty()) {
            rows.append("<div class=\"cd c sm\" style=\"padding:30px\">Belum ada kontribusi. Pinjamkan barangmu untuk mulai mengumpulkan"
                    + " poin.</div>");
        }
        String note = s.repeatNote() == null ? "" : "<div class=\"row\" style=\"background:#D8DFDA;color:#111;border-radius:12px;"
                + "padding:10px 14px;margin-top:14px;font-weight:600;align-items:flex-start\"><span style=\"font-size:26px;line-height:1\">" + Icons.i("bulb", 26) + "</span>"
                + esc(s.repeatNote()) + "</div>";
        return hd("Skor kontribusi", "") + "<div class=\"g2 rs\" style=\"grid-template-columns:1fr 1fr;align-items:start\"><div>"
                + "<div class=\"cd\" style=\"background:#FFD273;color:#111;display:flex;gap:16px;align-items:center\"><span"
                + " style=\"font-size:56px;font-weight:700\">" + s.semester().points() + "</span><div><b style=\"font-size:20px\">Poin semester"
                + " ini</b><div>" + s.semester().contributions() + " kontribusi - " + s.semester().people() + " orang berbeda</div><div>"
                + esc(s.semesterLabel()) + "</div></div>"
                + "<span style=\"margin-left:auto;font-size:28px;line-height:1\">" + Icons.i("circle-check", 28) + "</span></div>" + note + "<div class=\"sm\" style=\"margin:16px 0;"
                + "font-size:13px\">Poin tidak bergantung pada harga barang dan baru dihitung setelah kedua pihak mengonfirmasi pengembalian"
                + " tanpa adanya laporan terkait masalah pada saat peminjaman.</div><div class=\"row\" style=\"flex-wrap:wrap\">"
                + "<button class=\"btn bb\"" + go("summary") + ">Lihat kartu rekap semester</button><button class=\"btn bo\""
                + go("rules") + ">Cara poin dihitung</button></div></div><div><div style=\"margin-bottom:8px\"><b style=\"font-size:17px\">"
                + "Rincian terbaru</b><div class=\"sm\">Maksimal 10 transaksi terakhir semester ini</div></div>" + rows + "</div></div>";
    }

    static String rules() {
        String[][] st = {{"10", "Orang baru", "Pertama kali", "#DDE8E0"}, {"5", "Orang sama", "Kedua kali", "#D8DFDA"},
            {"2", "Orang sama", "Ketiga kali", "#FFD273"}, {"0", "Orang sama", "Keempat dst.", "#E0DCD7"}};
        StringBuilder b = new StringBuilder();
        for (String[] x : st) {
            b.append("<div class=\"tier\" style=\"background:").append(x[3]).append("\"><span class=\"tn\">").append(x[0])
                    .append("</span><span class=\"tu\">poin</span><b>").append(x[1]).append("</b><span>").append(x[2])
                    .append("</span></div>");
        }
        return hd("Sistem penghitungan poin", "") + "<div style=\"max-width:760px\"><p style=\"color:var(--mu);font-weight:600;font-size:15px\">"
                + "Poin dihitung dari siapa yang kamu bantu, bukan dari harga barang.</p><div class=\"tiers\">" + b
                + "</div><div class=\"cd\" style=\"line-height:1.55\"><b>Aturan Pemberian Poin Kontribusi</b><br>Poin kontribusi diberikan"
                + " kepada pengguna yang meminjamkan barang kepada pengguna lain setelah transaksi memenuhi ketentuan DelShare. Pengguna yang"
                + " memberikan barang secara cuma-cuma tidak memperoleh poin, sehingga pengguna yang memiliki lebih banyak barang atau"
                + " kemampuan ekonomi lebih tinggi tidak otomatis memperoleh keuntungan dalam sistem penilaian.<br>Pemberian poin mengikuti"
                + " ketentuan berikut:<ol><li>Pembatasan per barang: Barang yang sama hanya dapat menghasilkan poin dari satu transaksi"
                + " peminjaman dalam satu hari untuk mencegah peminjaman berulang demi mengumpulkan poin.</li><li>Pembatasan transaksi antar"
                + " pengguna: Perhitungan transaksi antara pengguna yang sama diatur ulang setiap semester.</li><li>Batas kontribusi harian:"
                + " Maksimal tiga transaksi peminjaman dapat menghasilkan poin bagi setiap pengguna dalam satu hari.</li><li>Konfirmasi"
                + " penyelesaian: Poin diberikan setelah pengembalian barang dikonfirmasi oleh kedua pihak dan tidak terdapat laporan masalah"
                + " yang masih terbuka terkait transaksi tersebut.</li></ol>Ketentuan ini bertujuan mendorong peminjaman barang yang"
                + " bertanggung jawab, mencegah manipulasi poin, dan menjaga agar penilaian kontribusi tidak semata-mata menguntungkan"
                + " pengguna yang memiliki lebih banyak barang.</div><div class=\"cd\" style=\"background:#D8DFDA;color:#111;margin-top:16px;"
                + "font-weight:600\"><b>Contoh</b><br>Kamu meminjamkan ke Rafi empat kali: 10 + 5 + 2 + 0 = 17 poin.<br>Meminjamkan ke empat"
                + " orang berbeda: 10 + 10 + 10 + 10 = 40 poin.<br>Kontribusi ke Rafi tetap tercatat, hanya poinnya yang turun.</div></div>";
    }

    static String summary(SummaryDocument d, byte[] pdf) {
        return hd("Ringkasan", "") + semesterCard(d, pdf);
    }

    /** Kartu rekap semester; fotonya sama dengan foto profil. */
    private static String semesterCard(SummaryDocument d, byte[] pdf) {
        User u = d.user();
        String[][] rows = {{"Kode verifikasi", d.verificationCode()}, {"Dibuat", Formatters.date(d.created())}, {"Dasar perhitungan", "Poin"}};
        StringBuilder b = new StringBuilder("<dl class=\"rkd\">");
        for (String[] r : rows) {
            b.append("<div><dt>").append(r[0]).append("</dt><dd>").append(esc(r[1])).append("</dd></div>");
        }
        String title = d.studentSemester() > 0 ? "SEMESTER " + d.studentSemester() : d.semesterLabel().toUpperCase(Locale.ROOT);
        String photo = u.photoPath() == null ? "<span>" + esc(u.fullName().substring(0, 1)) + "</span>"
                : "<img src=\"" + esc(u.photoPath()) + "\" alt=\"Foto " + esc(u.fullName()) + "\">";
        return "<div class=\"cd rk\"><div class=\"rkh\"><div class=\"rkp\"><b>" + title + "</b><div><strong>"
                + d.semester().points() + "</strong> " + d.semester().contributions() + " kontribusi - " + d.semester().people()
                + " orang berbeda</div></div><div class=\"rki\"><div class=\"rkf\">" + photo + "</div><div><b>"
                + esc(u.fullName()) + "</b><br>" + esc(u.nim()) + "<br>" + esc(u.prodi()) + "</div></div></div>" + b
                + "</dl><div class=\"sm\">" + esc(d.semesterLabel()) + ". Skor adalah indikator pendukung, tanpa peringkat"
                + " otomatis dan tanpa memperhitungkan harga barang. Penilaian akhir tetap oleh pihak kampus.</div>"
                + "<a class=\"btn bb bw noprint\" download=\"Ringkasan-Kontribusi-DelShare.pdf\" href=\"data:application/pdf;base64,"
                + Base64.getEncoder().encodeToString(pdf) + "\">" + Icons.i("download") + " Unduh PDF</a></div>";
    }

    // ------------------------------------------------------------------ Profil, Informasi, Pengaturan

    static String profileContribution(SummaryDocument d, byte[] pdf) {
        return semesterCard(d, pdf) + "<div class=\"row plk\"><a" + go("score") + ">Rincian poin</a><a" + go("rules")
                + ">Cara poin dihitung</a></div>";
    }

    static String profileItems(List<Item> items) {
        if (items.isEmpty()) {
            return "<div class=\"cd c\" style=\"padding:36px\">Belum ada barang yang kamu bagikan.<br><button class=\"btn bb\""
                    + " style=\"margin-top:14px\"" + go("add") + ">Tambah barang</button></div>";
        }
        StringBuilder b = new StringBuilder("<div class=\"grid pit\">");
        for (Item i : items) {
            b.append("<div class=\"cd ic\"").append(go("item/" + i.id())).append(">").append(Tpl.ph(i, 120))
                    .append("<div class=\"pin\"><b>").append(esc(i.name())).append("</b><div class=\"sm\">").append(Tpl.dot(i.status()))
                    .append(" ").append(i.status().label()).append(" · ").append(i.method().label()).append("</div></div></div>");
        }
        return b.append("</div><div class=\"row plk\"><a").append(go("items")).append(">Kelola barang</a></div>").toString();
    }

    /** Avatar yang bisa diklik beserta lembar pilihan ganti/hapus foto. */
    private static String avatarEditor(User u) {
        String remove = u.photoPath() == null ? "" : "<button class=\"btn bo bw\" data-confirm=\"Hapus foto profil?\""
                + act("removePhoto", "") + ">Hapus foto</button>";
        return "<button type=\"button\" class=\"avb\" data-toggle=\"pp\" aria-label=\"Ubah foto profil\">" + Tpl.av(u, 112)
                + "<i>" + Icons.i("camera", 16) + "</i></button><div class=\"ov\" id=\"pp\" hidden><div class=\"sh pps\">"
                + "<h3>Foto profil</h3><label class=\"btn bb bw\">" + (u.photoPath() == null ? "Unggah foto" : "Ganti foto")
                + "<input type=\"file\" accept=\"image/*\" data-file=\"avatar\" data-shrink class=\"vh\"></label>" + remove
                + "<button class=\"btn bo bw\" data-toggle=\"pp\">Batal</button></div></div>";
    }

    private static String pstat(String value, String label) {
        return "<div><b>" + value + "</b><span>" + label + "</span></div>";
    }

    static String profile(User u, ProfileStats st, String tab, String panel) {
        boolean ad = u.isAdmin();
        String who = "<div class=\"cd c pid\">" + avatarEditor(u) + "<h2>" + esc(u.fullName()) + "</h2><div>" + esc(u.prodi())
                + " · Angkatan " + esc(u.angkatan()) + "</div><div class=\"sm\" style=\"margin-top:6px\">" + (ad ? Icons.i("shield")
                + " Administrator" : "<span class=\"vf\">" + Icons.i("check") + "</span> Mahasiswa Terverifikasi") + "</div>";
        String edit = "<button class=\"btn bo bw bs\" style=\"margin-top:14px\"" + go("info") + ">Edit profil</button>";
        if (ad) {
            return hd("Profil Saya", "") + "<div style=\"max-width:420px\">" + who + edit + "</div></div>";
        }
        String rating = st.ratingCount() == 0 ? "–" : String.format(Locale.ROOT, "%.1f", st.ratingAverage());
        String stats = "<div class=\"pst\">" + pstat(String.valueOf(st.completedLoans()), "Transaksi selesai")
                + pstat(rating, st.ratingCount() == 0 ? "Belum ada ulasan" : "Rating dari " + st.ratingCount() + " ulasan")
                + pstat(String.valueOf(st.sharedItems()), "Barang dibagikan") + "</div>";
        String more = "<div class=\"row plk\" style=\"justify-content:center\"><a class=\"mo\"" + go("activity")
                + ">Aktivitas</a><a class=\"mo\"" + go("impact") + ">Dampak</a><a" + go("report") + ">Laporkan masalah</a></div>";
        String tabs = "<div class=\"ptabs\" role=\"tablist\">" + ptab(tab, "items", "Barang dibagikan")
                + ptab(tab, "score", "Kontribusi") + "</div>";
        return hd("Profil Saya", "") + "<div class=\"g2 rs\" style=\"grid-template-columns:320px 1fr;align-items:start\">"
                + who + stats + edit + more + "</div><div>" + tabs + panel + "</div></div>";
    }

    private static String ptab(String current, String key, String label) {
        boolean on = key.equals(current);
        return "<button type=\"button\" role=\"tab\" aria-selected=\"" + on + "\" class=\"" + (on ? "on" : "") + "\""
                + act("ptab", key) + ">" + label + "</button>";
    }

    static String info(User u, List<String> prodi, List<String> angkatan) {
        String photo = u.photoPath() == null ? Tpl.av(u, 96) : "<img src=\"" + esc(u.photoPath()) + "\" alt=\"\" style=\"width:96px;height:96px;"
                + "border-radius:50%;object-fit:cover\">";
        return hd("Informasi pribadi", "") + "<div class=\"cd\" style=\"max-width:640px\" data-scope><div class=\"row\" style=\"margin-bottom:6px\">"
                + "<div data-slot=\"photo:0\" data-max=\"512\" style=\"cursor:pointer;border-radius:50%;overflow:hidden;width:96px;height:96px\">"
                + photo + "</div><div class=\"sm\">Ketuk foto untuk mengganti foto profil.</div></div><div class=\"g2\"><div>"
                + "<label class=\"l\" style=\"margin-top:0\">Nama lengkap</label><input class=\"in\" name=\"name\" value=\"" + esc(u.fullName())
                + "\"></div><div><label class=\"l\" style=\"margin-top:0\">NIM</label><input class=\"in\" name=\"nim\" value=\"" + esc(u.nim())
                + "\"></div><div><label class=\"l\">Program studi</label><select class=\"in\" name=\"prodi\">" + Tpl2.options(prodi, u.prodi())
                + "</select></div><div><label class=\"l\">Angkatan</label><select class=\"in\" name=\"angkatan\">" + Tpl2.options(angkatan, u.angkatan())
                + "</select></div><div><label class=\"l\">Email</label><input class=\"in\" name=\"email\" value=\"" + esc(u.email())
                + "\"></div><div><label class=\"l\">Nomor WhatsApp</label><input class=\"in\" name=\"wa\" value=\""
                + esc(u.whatsapp() == null ? "" : u.whatsapp()) + "\"></div></div><div class=\"er\" id=\"ue\"></div><button class=\"btn bg\""
                + act("saveInfo", "") + ">Simpan</button></div>";
    }

    static String settings() {
        return hd("Pengaturan", "") + "<div class=\"cd\" style=\"max-width:520px\" data-scope><h3>Ganti password</h3><input class=\"in\""
                + " name=\"old\" type=\"password\" placeholder=\"Password lama\" style=\"margin-top:10px\"><input class=\"in\" name=\"fresh\""
                + " type=\"password\" placeholder=\"Password baru (min. 8 karakter)\" style=\"margin-top:8px\"><div class=\"er\" id=\"pe\"></div>"
                + "<button class=\"btn bb\"" + act("savePw", "") + ">Simpan password</button><hr style=\"border:0;border-top:1px solid var(--ln);"
                + "margin:20px 0\"><button class=\"btn bo bw\"" + act("logout", "") + ">Keluar</button></div>";
    }

    // ------------------------------------------------------------------ Notifikasi (R.notif)

    private static String block(String title, List<UserNotification> l, LocalDate today) {
        if (l.isEmpty()) {
            return "";
        }
        StringBuilder b = new StringBuilder("<h3 style=\"margin:18px 0 8px;color:var(--mu);font-size:15px\">" + title + "</h3>");
        for (UserNotification n : l) {
            b.append("<div class=\"cd row\"").append(act("open", String.valueOf(n.id()))).append(" style=\"margin-bottom:10px;cursor:pointer;")
                    .append("background:").append(n.unread() ? "color-mix(in srgb,var(--g) 30%,var(--cd))" : "var(--cd)").append("\"><div style=\"font-size:26px;")
                    .append("width:44px;height:44px;border-radius:10px;background:var(--in);display:flex;align-items:center;justify-content:center\">")
                    .append(Icons.notification(n.icon())).append("</div><div style=\"flex:1\"><b>").append(esc(n.title())).append("</b><div>").append(esc(n.text()))
                    .append("</div><div class=\"sm\">").append(Formatters.dayLabel(n.date(), today)).append(", ").append(Formatters.time(n.time()))
                    .append("</div></div>").append(n.unread() ? "<i style=\"width:12px;height:12px;border-radius:50%;background:#2e9b3f\"></i>" : "")
                    .append("</div>");
        }
        return b.toString();
    }

    static String notifications(List<UserNotification> items, boolean unreadOnly, LocalDate today) {
        List<UserNotification> now = items.stream().filter(n -> n.date().equals(today)).toList();
        List<UserNotification> before = items.stream().filter(n -> !n.date().equals(today)).toList();
        return hd("Notifikasi", "<button class=\"btn bo bs\"" + act("readAll", "") + ">Tandai semua dibaca</button>")
                + "<div class=\"row\" style=\"margin-bottom:6px\"><span class=\"chip" + (unreadOnly ? "" : " on") + "\"" + act("filter", "all")
                + ">Semua</span><span class=\"chip" + (unreadOnly ? " on" : "") + "\"" + act("filter", "un") + ">Belum dibaca</span></div>"
                + "<div style=\"max-width:720px\">" + block("Hari ini", now, today) + block("Sebelumnya", before, today)
                + (items.isEmpty() ? "<div class=\"cd c sm\" style=\"margin-top:14px;padding:40px\">Tidak ada notifikasi.</div>" : "") + "</div>";
    }
}
