package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.go;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Report;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase.Dashboard;
import java.util.List;
import java.util.Map;

/** Markup halaman admin: R.adash, R.areports, R.ausers, R.aitems pada index.html prototipe. */
final class TplAdmin {

    private TplAdmin() {
    }

    private static String stc(String a, long b, String c) {
        return "<div class=\"cd\"><div class=\"sm\">" + a + "</div><div style=\"font-size:34px;font-weight:800\">" + b
                + "</div><div class=\"sm\">" + c + "</div></div>";
    }

    static String dashboard(Dashboard d, List<Report> reports, Map<Integer, User> users) {
        StringBuilder rows = new StringBuilder();
        for (Report r : reports.stream().limit(5).toList()) {
            User u = users.get(r.userId());
            rows.append("<tr").append(go("admin/reports")).append(" style=\"cursor:pointer\"><td>").append(esc(u == null ? "-" : u.name()))
                    .append("</td><td>").append(r.type().label()).append("</td><td>").append(esc(r.itemName())).append("</td><td>")
                    .append(Formatters.date(r.createdAt().toLocalDate())).append("</td><td>").append(r.status().label()).append("</td></tr>");
        }
        return "<h1 style=\"font-size:26px;margin-bottom:14px\">Dashboard Admin</h1><div class=\"g4\">"
                + stc("Pengguna", d.users(), "mahasiswa terdaftar") + stc("Barang", d.activeItems(), "di katalog")
                + stc("Transaksi aktif", d.activeLoans(), d.finishedLoans() + " selesai")
                + stc("Laporan terbuka", d.openReports(), d.totalReports() + " total") + "</div><div class=\"cd\" style=\"margin-top:16px\">"
                + "<div class=\"row\"><h3 style=\"flex:1\">Laporan terbaru</h3><a" + go("admin/reports") + ">Kelola " + Icons.i("arrow-right") + "</a></div>"
                + (reports.isEmpty() ? "<div class=\"sm\">Belum ada laporan.</div>" : "<table><tr><th>Pelapor</th><th>Jenis</th><th>Barang</th>"
                        + "<th>Tanggal</th><th>Status</th></tr>" + rows + "</table>") + "</div>";
    }

    static String reports(List<Report> all, Map<Integer, User> users) {
        StringBuilder b = new StringBuilder();
        for (Report r : all) {
            User u = users.get(r.userId());
            StringBuilder ph = new StringBuilder();
            for (String p : r.photos()) {
                ph.append("<a href=\"").append(esc(p)).append("\" target=\"_blank\" rel=\"noopener\"><img src=\"").append(esc(p))
                        .append("\" alt=\"Bukti\" style=\"width:90px;height:70px;object-fit:cover;border-radius:8px\"></a>");
            }
            String sheet = "<div class=\"ov\" id=\"ovr" + r.id() + "\" hidden><div class=\"sh\"><h3>Selesaikan laporan</h3><label class=\"l\""
                    + " style=\"margin-top:0\">Hasil &amp; tindak lanjut</label><textarea class=\"in\" name=\"res\" rows=\"4\"></textarea>"
                    + "<div class=\"er\" id=\"rre" + r.id() + "\"></div><button class=\"btn bg bw\"" + act("resolve", String.valueOf(r.id()))
                    + ">Simpan &amp; tandai selesai</button></div></div>";
            b.append("<div class=\"cd\" style=\"margin-bottom:12px\" data-scope><div class=\"row\" style=\"flex-wrap:wrap\"><b style=\"flex:1\">")
                    .append(r.type().label()).append(": ").append(esc(r.itemName())).append("</b>").append(TplReport.pill(r.status()))
                    .append("</div><div class=\"sm\">Pelapor: ").append(esc(u == null ? "-" : u.name())).append(" (")
                    .append(esc(u == null ? "-" : u.nim())).append(") · ").append(Formatters.date(r.incidentDate())).append(" · ")
                    .append(esc(r.location())).append("</div><p>").append(esc(r.chronology())).append("</p>")
                    .append(ph.length() > 0 ? "<div class=\"row\">" + ph + "</div>" : "")
                    .append(r.resolution() != null ? "<div class=\"sm\" style=\"margin-top:6px\">Catatan admin: " + esc(r.resolution())
                            + "</div>" : "");
            if (r.status() != ReportStatus.SELESAI) {
                b.append("<div class=\"row\" style=\"margin-top:10px;flex-wrap:wrap\">")
                        .append(r.status() == ReportStatus.DITERIMA ? "<button class=\"btn bb bs\"" + act("review", String.valueOf(r.id()))
                                + ">Mulai tinjau</button>" : "")
                        .append("<button class=\"btn bg bs\" data-toggle=\"ovr").append(r.id()).append("\">Selesaikan</button></div>")
                        .append(sheet);
            }
            b.append("</div>");
        }
        return "<h1 style=\"font-size:24px;margin-bottom:14px\">Laporan masalah</h1>"
                + (all.isEmpty() ? "<div class=\"cd c sm\" style=\"padding:40px\">Belum ada laporan.</div>" : b);
    }

    static String users(List<User> students, Map<Integer, Integer> points) {
        StringBuilder rows = new StringBuilder();
        for (User u : students) {
            String id = String.valueOf(u.id());
            rows.append("<tr data-row><td><div class=\"row\">").append(Tpl.av(u, 30)).append(esc(u.name())).append("</div></td><td>")
                    .append(esc(u.nim())).append("</td><td>").append(esc(u.prodi())).append("</td><td>").append(esc(u.email()))
                    .append("</td><td>").append(points.getOrDefault(u.id(), 0)).append("</td><td>")
                    .append(u.blocked() ? "<span class=\"pill pr\">Nonaktif</span>" : "<span class=\"pill pg\">Aktif</span>")
                    .append("</td><td data-scope><div class=\"row\" style=\"flex-wrap:wrap;gap:6px\"><button class=\"btn bo bs\"")
                    .append(act("block", id)).append(">").append(u.blocked() ? "Aktifkan" : "Nonaktifkan")
                    .append("</button><button class=\"btn bo bs\" data-toggle=\"ovp").append(id).append("\">Atur ulang password</button>")
                    .append("<button class=\"btn bo bs\"").append(go("user-movements/" + id)).append(">Pergerakan</button></div>")
                    .append("<div class=\"ov\" id=\"ovp").append(id).append("\" hidden><div class=\"sh\"><h3>Atur ulang password ")
                    .append(esc(u.name())).append("</h3><input class=\"in\" name=\"pw\" type=\"password\" placeholder=\"Password sementara"
                            + " (minimal 8 karakter)\"><div class=\"er\" id=\"pwe").append(id).append("\"></div><button class=\"btn bb bw\"")
                    .append(act("reset", id)).append(">Simpan</button></div></div></td></tr>");
        }
        return "<h1 style=\"font-size:24px;margin-bottom:14px\">Pengguna</h1><input class=\"in\" placeholder=\"Cari pengguna...\""
                + " data-filter=\"ut\" style=\"max-width:360px;margin-bottom:12px\"><div class=\"cd\" style=\"overflow:auto\"><table id=\"ut\">"
                + "<tr><th>Nama</th><th>NIM</th><th>Prodi</th><th>Email</th><th>Poin sem.</th><th>Status</th><th></th></tr>" + rows
                + "</table></div>";
    }

    static String items(List<Item> items, boolean deleted, Map<Integer, User> owners) {
        StringBuilder rows = new StringBuilder();
        for (Item i : items) {
            String id = String.valueOf(i.id());
            User o = owners.get(i.ownerId());
            rows.append("<tr><td>").append(esc(i.name())).append("</td><td>").append(i.category().label()).append("</td><td>")
                    .append(esc(o == null ? "-" : o.name())).append("</td><td>").append(i.method().label()).append("</td><td>")
                    .append(deleted ? esc(i.deleteReason() == null ? "-" : i.deleteReason()) : Tpl.dot(i.status()) + " " + i.status().label())
                    .append("</td><td data-scope><div class=\"row\" style=\"flex-wrap:wrap;gap:6px\"><button class=\"btn bo bs\"")
                    .append(go("item/" + id)).append(">Lihat</button><button class=\"btn bo bs\"").append(go("chat/" + i.ownerId()))
                    .append(">Hubungi pemilik</button>");
            if (deleted) {
                rows.append("<button class=\"btn bg bs\"").append(act("restore", id)).append(">Pulihkan</button></div></td></tr>");
            } else {
                rows.append("<button class=\"btn br bs\" data-toggle=\"ovx").append(id).append("\">Tangguhkan</button></div>")
                        .append("<div class=\"ov\" id=\"ovx").append(id).append("\" hidden><div class=\"sh\"><h3>Tangguhkan ")
                        .append(esc(i.name())).append("</h3><input class=\"in\" name=\"reason\" placeholder=\"Alasan (wajib)\"><div class=\"er\""
                                + " id=\"xe").append(id).append("\"></div><button class=\"btn br bw\"").append(act("suspend", id))
                        .append(">Tangguhkan</button></div></div></td></tr>");
            }
        }
        return "<h1 style=\"font-size:24px;margin-bottom:14px\">Barang</h1><div class=\"row\" style=\"margin-bottom:10px\"><span class=\"chip"
                + (deleted ? "" : " on") + "\"" + act("tab", "active") + ">Aktif</span><span class=\"chip" + (deleted ? " on" : "") + "\""
                + act("tab", "deleted") + ">Dihapus/ditangguhkan</span></div><div class=\"cd\" style=\"overflow:auto\"><table><tr><th>Barang</th>"
                + "<th>Kategori</th><th>Pemilik</th><th>Metode</th><th>" + (deleted ? "Alasan" : "Status") + "</th><th></th></tr>" + rows
                + "</table>" + (items.isEmpty() ? "<div class=\"sm c\" style=\"padding:20px\">Tidak ada barang.</div>" : "") + "</div>";
    }
}
