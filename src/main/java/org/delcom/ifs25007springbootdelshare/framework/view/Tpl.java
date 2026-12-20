package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionLog;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionTag;
import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase.Window;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemCard;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemDetail;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.LoanView;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.OwnedItem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Pembuat markup HTML yang meniru tampilan prototipe DelShare (kelas CSS yang sama: top, cd, ic, pill, dot, ...).
 * Murni Java (tanpa Vaadin) agar bisa dipratinjau dan diuji terpisah.
 */
public final class Tpl {

    private Tpl() {}

    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** Atribut klik yang diteruskan ke server: navigasi ke path. */
    public static String go(String path) {
        return " data-act=\"go\" data-arg=\"" + esc(path) + "\"";
    }

    /** Atribut klik yang memanggil aksi server dengan argumen. */
    public static String act(String action, Object arg) {
        return " data-act=\"" + action + "\" data-arg=\"" + esc(String.valueOf(arg)) + "\"";
    }

    public static String logo(String style) {
        return "<img src=\"/icons/logo.png\" alt=\"DelShare\" style=\"" + style + "\">";
    }

    public static String bot(String style) {
        return "<img src=\"/icons/bot.png\" alt=\"\" style=\"" + style + "\">";
    }

    /** Foto barang atau emoji kategori. */
    public static String ph(Item i, Integer height) {
        String style = height == null ? "" : "height:" + height + "px;font-size:" + height / 2 + "px";
        String body = i.imagePath() != null ? "<img src=\"" + esc(i.imagePath()) + "\" alt=\"" + esc(i.name()) + "\">"
                : Icons.category(i.category(), height == null ? 56 : height / 2);
        return "<div class=\"ph\" style=\"" + style + "\">" + body + "</div>";
    }

    public static String av(User u, int size) {
        if (u.photoPath() != null) {
            return "<img class=\"av\" src=\"" + esc(u.photoPath()) + "\" alt=\"\" style=\"width:" + size + "px;height:"
                    + size + "px\">";
        }
        String initial = u.name() == null || u.name().isEmpty() ? "?" : u.name().substring(0, 1);
        return "<span class=\"av\" style=\"width:" + size + "px;height:" + size + "px;font-size:"
                + String.format(Locale.ROOT, "%.1f", size / 2.3) + "px\">" + esc(initial) + "</span>";
    }

    public static String dot(ItemStatus s) {
        return "<span class=\"dot " + s.label() + "\"></span>";
    }

    public static String pill(LoanStatus s) {
        String cls = switch (s) {
            case MENUNGGU_PERSETUJUAN -> "py";
            case DISETUJUI -> "pb";
            case SEDANG_DIPINJAM -> "pg";
            case SELESAI -> "pgy";
            case DITOLAK, DIBATALKAN -> "pr";
        };
        return "<span class=\"pill " + cls + "\">" + s.label() + "</span>";
    }

    private static final String CLOCK = "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2.6\""
            + " stroke-linecap=\"round\" stroke-linejoin=\"round\"><circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"M12 7v5l3 2\"/></svg>";

    /** Lencana sisa waktu pinjam; kosong bila tidak berlaku. */
    public static String ltm(Integer daysLeft) {
        if (daysLeft == null) {
            return "";
        }
        boolean bad = daysLeft < 0;
        return "<span class=\"ltm" + (bad ? " lt-bad" : "") + "\" title=\""
                + (bad ? "Melewati batas kembali" : "Sisa waktu peminjaman") + "\">" + CLOCK
                + Formatters.daysLeft(daysLeft) + "</span>";
    }

    /** Kartu barang pada beranda dan pencarian. */
    public static String icard(ItemCard c, LocalDateTime now) {
        Item i = c.item();
        String rating = c.ratingCount() > 0 ? Icons.i("star") + " " + String.format(Locale.ROOT, "%.1f", c.ratingAverage()) : "Baru";
        String fresh = c.fresh() ? "<span class=\"newb\">BARU</span>" : "";
        String freshText = c.fresh() && i.createdAt() != null
                ? "<span class=\"newt\">Baru · " + Formatters.ago(i.createdAt(), now) + "</span>" : "";
        return "<div class=\"cd ic" + (c.fresh() ? " isnew" : "") + "\"" + go("item/" + i.id())
                + " style=\"cursor:pointer\"><div style=\"position:relative\">" + ph(i, null)
                + "<span class=\"pill pgy\" style=\"position:absolute;left:8px;top:8px;background:var(--cd)\">"
                + i.method().label() + "</span><b style=\"position:absolute;right:8px;top:8px;background:var(--cd);"
                + "border-radius:8px;padding:1px 7px;font-size:12px\">" + rating + "</b>" + fresh
                + "</div><div style=\"padding:12px 14px\"><b style=\"font-size:16px\">" + esc(i.name())
                + "</b><div class=\"sm\" style=\"margin-top:3px\">" + i.category().label() + " · "
                + esc(c.owner().firstName()) + "</div><div style=\"margin-top:8px;font-weight:600;font-size:13px\">"
                + dot(i.status()) + " " + i.status().label() + freshText + "</div></div></div>";
    }

    // ------------------------------------------------------------------ kerangka

    /** Satu butir menu atas: path rute, label, dan apakah aktif. */
    public record NavLink(String path, String label, boolean badge) {}

    public static String header(User me, List<NavLink> links, String current, long unread, long chatUnread) {
        boolean admin = me.isAdmin();
        StringBuilder nav = new StringBuilder();
        for (NavLink l : links) {
            nav.append("<a class=\"").append(isOn(l.path(), current) ? "on" : "").append("\"").append(go(l.path()))
                    .append(">").append(l.label())
                    .append(l.badge() && chatUnread > 0 ? "<i class=\"nb2\">" + chatUnread + "</i>" : "").append("</a>");
        }
        String bell = "<a class=\"bk\"" + go("notifications") + " style=\"position:relative;color:var(--tx)\">" + Icons.i("bell", 22)
                + (unread > 0 ? "<i style=\"position:absolute;right:2px;top:0;min-width:16px;height:16px;"
                        + "border-radius:8px;background:#e33;color:#fff;font:700 10px/16px Ubuntu,system-ui,sans-serif;"
                        + "text-align:center;font-style:normal\">" + unread + "</i>" : "") + "</a>";
        String quick = admin ? "" : "<button class=\"btn bg bs dn\"" + go("add")
                + ">" + Icons.i("plus") + " Tambah barang</button>";
        String verified = admin ? "Administrator" : Icons.i("check") + " Mahasiswa Terverifikasi";
        String menu = "<div style=\"position:relative\"><a data-toggle=\"dd\" style=\"display:flex;gap:8px;"
                + "align-items:center;color:var(--tx);cursor:pointer\">" + av(me, 36) + "<b class=\"dn\">"
                + esc(me.firstName()) + "</b></a><div class=\"dd\" id=\"dd\" hidden><div class=\"ddh\">" + av(me, 40)
                + "<div><b>" + esc(me.fullName()) + "</b><div class=\"sm\">" + esc(me.email()) + "</div><div class=\"ddv\">"
                + verified + "</div></div></div><a" + go("profile") + ">" + Icons.i("user") + " Profil saya</a>"
                + (admin ? "" : "<a" + go("items") + ">" + Icons.i("package") + " Kelola barang saya</a>")
                + "<a" + go("settings") + ">" + Icons.i("settings") + " Pengaturan</a><a" + act("logout", "")
                + " style=\"color:#d33\">" + Icons.i("logout") + " Keluar</a></div></div>";
        return "<header class=\"top\"><div class=\"in2\"><div class=\"lg\"" + go("") + " style=\"cursor:pointer\">"
                + logo("") + "</div><nav class=\"nl\">" + nav + "</nav><span style=\"flex:1\" class=\"mo\"></span>"
                + Icons.themeToggle() + quick + bell + menu + "</div></header>";
    }

    private static boolean isOn(String path, String current) {
        String p = current == null ? "" : current;
        if (path.isEmpty()) {
            return p.isEmpty();
        }
        return p.equals(path) || p.startsWith(path + "/") || ("search".equals(path) && (p.startsWith("item")
                || p.startsWith("borrow")));
    }

    public static String bottomNav(boolean admin, List<NavLink> links, String current, long chatUnread) {
        if (admin) {
            String[] icons = {"dashboard", "users", "flag", "package", "message"};
            StringBuilder sb = new StringBuilder("<nav class=\"bnav bnav-admin\">");
            for (int i = 0; i < links.size() && i < icons.length; i++) {
                NavLink l = links.get(i);
                sb.append("<a class=\"").append(isOn(l.path(), current) ? "on" : "").append("\"").append(go(l.path()))
                        .append("><span style=\"font-size:22px\">").append(Icons.i(icons[i], 22)).append("</span><span>")
                        .append(l.label()).append("</span></a>");
            }
            return sb.append("</nav>").toString();
        }
        String cb = chatUnread > 0 ? "<i class=\"nb2 nbm\">" + chatUnread + "</i>" : "";
        return "<nav class=\"bnav\"><a class=\"" + (isOn("", current) ? "on" : "") + "\"" + go("")
                + "><span style=\"font-size:22px\">" + Icons.i("home", 22) + "</span><span>Home</span></a><a class=\""
                + (isOn("search", current) ? "on" : "") + "\"" + go("search")
                + "><span style=\"font-size:22px\">" + Icons.i("search", 22) + "</span><span>Cari</span></a><a class=\"add\"" + go("add")
                + "><i>" + Icons.i("plus", 24) + "</i><span>Tambah</span></a><a class=\"" + (isOn("chat", current) ? "on" : "") + "\""
                + go("chat") + "><span style=\"font-size:22px\">" + Icons.i("message", 22) + "</span><span>Pesan</span>" + cb + "</a><a class=\""
                + (isOn("profile", current) ? "on" : "") + "\"" + go("profile")
                + "><span style=\"font-size:22px\">" + Icons.i("user", 22) + "</span><span>Profil</span></a></nav>";
    }

    // ------------------------------------------------------------------ halaman autentikasi

    /**
     * Panel kiri halaman masuk/daftar: lukisan kampus yang berganti perlahan, logo di pojok, kalimat di bawah.
     * Gambar memakai berkas yang sama dengan halaman muka (landing/*.webp).
     */
    private static String authSide() {
        return "<div class=\"l1 ds-side\"><div class=\"sd-bg\" aria-hidden=\"true\"><i style=\"background-image:"
                + "url(/landing/bg2.webp)\"></i><i style=\"background-image:url(/landing/s3.webp)\"></i><i "
                + "style=\"background-image:url(/landing/s1.webp)\"></i></div><div class=\"sd-top\"><span class=\"lg\""
                + go("welcome") + ">" + logo("") + "</span></div><div class=\"sd-bot\"><h2>Share More.<br>Waste Less."
                + "</h2><p>Platform berbagi dan meminjamkan barang tak terpakai guna membangun kepedulian &amp; "
                + "mengurangi pemborosan sumber daya.</p><small>Dari mahasiswa, untuk mahasiswa Institut Teknologi Del."
                + "</small></div></div>";
    }

    private static final String GOOGLE_G = "<svg width=\"18\" height=\"18\" viewBox=\"0 0 48 48\" aria-hidden=\"true\">"
            + "<path fill=\"#EA4335\" d=\"M24 9.5c3.5 0 6.6 1.2 9.1 3.6l6.8-6.8C35.8 2.4 30.3 0 24 0 14.6 0 6.5 5.4 2.6 "
            + "13.2l7.9 6.1C12.4 13.6 17.7 9.5 24 9.5z\"/><path fill=\"#4285F4\" d=\"M46.5 24.5c0-1.6-.1-3.1-.4-4.5H24v9h"
            + "12.7c-.6 3-2.3 5.5-4.8 7.2l7.6 5.9c4.4-4.1 7-10.1 7-17.6z\"/><path fill=\"#FBBC05\" d=\"M10.5 28.7A14.5 "
            + "14.5 0 0 1 9.5 24c0-1.6.3-3.2.8-4.7l-7.9-6.1A24 24 0 0 0 0 24c0 3.9.9 7.5 2.6 10.8l7.9-6.1z\"/>"
            + "<path fill=\"#34A853\" d=\"M24 48c6.5 0 11.9-2.1 15.9-5.8l-7.6-5.9c-2.1 1.4-4.9 2.3-8.3 2.3-6.3 0-11.6-4.1"
            + "-13.5-9.8l-7.9 6.1C6.4 42.6 14.5 48 24 48z\"/></svg>";

    /**
     * Tombol Google bergaya DelShare. Saat konfigurasi Firebase tersedia, tombol ini (#gbtn) membuka jendela masuk
     * Google lewat Firebase Authentication (dipasang oleh HtmlPage#initGoogle); bila belum, tombol menampilkan petunjuk.
     */
    private static String googleButton(String label, boolean enabled) {
        return "<div class=\"gw\"><button type=\"button\" class=\"btn bo bw gb\"" + (enabled ? " id=\"gbtn\"" : act("google-off", ""))
                + ">" + GOOGLE_G + "<span>" + label + "</span></button></div><div class=\"er\" id=\"ge\"></div>";
    }

    private static String divider(String text) {
        return "<div class=\"or\"><span>" + text + "</span></div>";
    }

    public static String login(boolean demo, boolean google) {
        String demoButtons = demo
                ? "<div class=\"sm c\" style=\"margin:18px 0 8px\">atau coba tanpa mendaftar</div><div class=\"row\">"
                        + "<button class=\"btn bo bw bs\"" + act("demo", "michael") + ">Akun demo mahasiswa</button>"
                        + "<button class=\"btn bo bw bs\"" + act("demo", "luffy") + ">Akun demo lain</button></div>"
                : "";
        return "<main class=\"auth\">" + authSide() + "<div class=\"r1\"><div class=\"atl\">" + Icons.themeToggle() + "</div><div class=\"f\" data-scope=\"1\">"
                + "<div class=\"mo\" style=\"justify-content:center;margin-bottom:12px\"><div class=\"lg\">" + logo("")
                + "</div></div><h1 style=\"font-size:30px\"><span style=\"color:#E54D37\">Welcome</span> "
                + "<span style=\"color:#1E3127\" class=\"bk2\">Back</span></h1><div class=\"sm\" style=\"margin:6px 0 18px;"
                + "font-size:14px\">Log in to DelShare Institut Teknologi Del</div>"
                + googleButton("Masuk dengan Google", google) + divider("atau masuk dengan akun DelShare")
                + "<label class=\"l\" for=\"login-username\" style=\"margin-top:0\">Username or email</label>"
                + "<input class=\"in\" id=\"login-username\" name=\"u\" placeholder=\"username, email, atau NIM\" "
                + "autocomplete=\"username\" data-enter=\"login\">"
                + "<label class=\"l\" for=\"login-password\">Password</label><input class=\"in\" id=\"login-password\" "
                + "name=\"p\" type=\"password\" autocomplete=\"current-password\" data-enter=\"login\">"
                + "<div style=\"text-align:right;margin-top:8px\"><a style=\"font-weight:700;font-size:13px;color:var(--lk)\""
                + act("forgot", "") + ">Forgot Password?</a></div><div class=\"er\" id=\"le\"></div>"
                + "<button class=\"btn bw\" id=\"login-submit\" style=\"padding:12px\"" + act("login", "") + ">Log In</button>"
                + demoButtons + "<div class=\"c\" style=\"margin-top:18px\">Belum punya akun? <a" + go("register")
                + " style=\"font-weight:700\">Daftar</a></div></div></div></main>";
    }

    private static String options(List<String> values, String placeholder) {
        return options(values, placeholder, null);
    }

    private static String options(List<String> values, String placeholder, String selected) {
        return "<option value=\"\">" + placeholder + "</option>" + values.stream()
                .map(v -> "<option" + (v.equals(selected) ? " selected" : "") + ">" + esc(v) + "</option>")
                .collect(Collectors.joining());
    }

    public static String register(List<String> prodi, List<String> angkatan, boolean google) {
        return "<main class=\"auth\">" + authSide() + "<div class=\"r1\"><div class=\"atl\">" + Icons.themeToggle() + "</div><div class=\"f\" data-scope=\"1\">"
                + "<div class=\"mo\" style=\"justify-content:center;margin-bottom:12px\"><div class=\"lg\">" + logo("")
                + "</div></div><h1 style=\"font-size:28px\">Buat akun DelShare</h1><div class=\"sm\" style=\"margin:6px 0 18px;"
                + "font-size:14px\">Daftar cepat dengan Google, atau isi sendiri dengan data mahasiswa IT Del.</div>"
                + googleButton("Daftar cepat dengan Google", google) + divider("atau isi manual")
                + "<label class=\"l\" style=\"margin-top:0\">Username<i>*</i></label><input class=\"in\" name=\"username\" "
                + "autocomplete=\"username\">"
                + "<label class=\"l\">Nama lengkap<i>*</i></label><input class=\"in\" name=\"fullName\">"
                + "<div class=\"g2\"><div><label class=\"l\">NIM<i>*</i></label><input class=\"in\" name=\"nim\" "
                + "placeholder=\"11S25007\"></div><div><label class=\"l\">Angkatan<i>*</i></label><select class=\"in\" "
                + "name=\"angkatan\">" + options(angkatan, "Pilih") + "</select></div></div>"
                + "<label class=\"l\">Program studi<i>*</i></label><select class=\"in\" name=\"prodi\">"
                + options(prodi, "Pilih program studi") + "</select>"
                + "<label class=\"l\">Email<i>*</i></label><input class=\"in\" name=\"email\" type=\"email\" "
                + "placeholder=\"nama@students.del.ac.id\"><label class=\"l\">Nomor WhatsApp<i>*</i></label>"
                + "<input class=\"in\" name=\"wa\" placeholder=\"08xxxxxxxxxx\"><div class=\"g2\"><div>"
                + "<label class=\"l\">Password<i>*</i></label><input class=\"in\" name=\"pw\" type=\"password\" "
                + "placeholder=\"minimal 8 karakter\"></div><div><label class=\"l\">Ulangi<i>*</i></label>"
                + "<input class=\"in\" name=\"pw2\" type=\"password\"></div></div>"
                + "<label style=\"display:flex;gap:8px;margin-top:14px;font-size:13px\"><input type=\"checkbox\" "
                + "name=\"agree\">Saya setuju dengan ketentuan penggunaan DelShare.</label><div class=\"er\" id=\"rer\">"
                + "</div><button class=\"btn bg bw\" style=\"padding:12px\"" + act("register", "") + ">Daftar</button>"
                + "<div class=\"c\" style=\"margin-top:14px\">Sudah punya akun? <a" + go("login")
                + " style=\"font-weight:700\">Masuk</a></div></div></div></main>";
    }

    /** Langkah kedua daftar cepat: akun Google sudah terhubung, pengguna melengkapi data yang belum ada. */
    public static String registerGoogle(GoogleProfile g, List<String> prodi, List<String> angkatan,
            String usernameSuggestion) {
        String pic = g.pictureUrl() != null && g.pictureUrl().startsWith("https://")
                ? "<img src=\"" + esc(g.pictureUrl()) + "\" alt=\"\" referrerpolicy=\"no-referrer\">"
                : "<b>" + esc(g.name().isEmpty() ? "?" : g.name().substring(0, 1).toUpperCase()) + "</b>";
        return "<main class=\"auth\">" + authSide() + "<div class=\"r1\"><div class=\"atl\">" + Icons.themeToggle() + "</div><div class=\"f\" data-scope=\"1\">"
                + "<div class=\"mo\" style=\"justify-content:center;margin-bottom:12px\"><div class=\"lg\">" + logo("")
                + "</div></div><h1 style=\"font-size:28px\">Satu langkah lagi</h1><div class=\"sm\" style=\"margin:6px 0 16px;"
                + "font-size:14px\">Akun Google sudah terhubung. Lengkapi data berikut agar akun DelShare-mu siap dipakai."
                + "</div><div class=\"gcard\"><span class=\"gav\">" + pic + "</span><div class=\"gin\"><b>"
                + esc(g.name()) + "</b><span>" + esc(g.email()) + "</span></div><em>" + Icons.i("check") + " Terhubung</em></div>"
                + "<label class=\"l\">Username<i>*</i></label><input class=\"in\" name=\"username\" value=\""
                + esc(usernameSuggestion) + "\" autocomplete=\"username\">"
                + "<label class=\"l\">Nama lengkap<i>*</i></label><input class=\"in\" name=\"fullName\" value=\""
                + esc(g.name()) + "\">"
                + "<div class=\"g2\"><div><label class=\"l\">NIM<i>*</i></label><input class=\"in\" name=\"nim\" "
                + "placeholder=\"11S25007\"></div><div><label class=\"l\">Angkatan<i>*</i></label><select class=\"in\" "
                + "name=\"angkatan\">" + options(angkatan, "Pilih") + "</select></div></div>"
                + "<label class=\"l\">Program studi<i>*</i></label><select class=\"in\" name=\"prodi\">"
                + options(prodi, "Pilih program studi") + "</select>"
                + "<label class=\"l\">Nomor WhatsApp<i>*</i></label><input class=\"in\" name=\"wa\" "
                + "placeholder=\"08xxxxxxxxxx\" data-enter=\"register-google\">"
                + "<label style=\"display:flex;gap:8px;margin-top:14px;font-size:13px\"><input type=\"checkbox\" "
                + "name=\"agree\">Saya setuju dengan ketentuan penggunaan DelShare.</label><div class=\"er\" id=\"rer\">"
                + "</div><button class=\"btn bg bw\" style=\"padding:12px\"" + act("register-google", "")
                + ">Selesaikan pendaftaran</button><div class=\"c\" style=\"margin-top:14px\">Bukan akun ini? <a"
                + act("google-cancel", "") + " style=\"font-weight:700\">Pakai cara lain</a></div></div></div></main>";
    }

    // ------------------------------------------------------------------ beranda

    /** Satu baris aktivitas ringkas pada beranda. */
    public record MiniLoan(LoanView view, boolean iAmOwner, Integer daysLeft) {}

    public static String home(User me, Window semester, List<ItemCard> suggestions, List<MiniLoan> loans, long incoming,
            List<User> online, LocalDateTime now) {
        String[][] cats = {{"Akademik", "#DDE8E0", "book"}, {"Elektronik", "#D8DFDA", "plug"},
            {"Pakaian", "#E0DCD7", "shirt"}, {"Lainnya", "#FFD273", "dots"}};
        StringBuilder catHtml = new StringBuilder();
        for (String[] c : cats) {
            catHtml.append("<div").append(go("search?category=" + categoryName(c[0]))).append(" class=\"stat\" style=\""
                    + "background:").append(c[1]).append(";cursor:pointer;box-shadow:var(--sh)\"><div style=\"font-size:24px\">")
                    .append(Icons.i(c[2], 26)).append("</div>").append(c[0]).append("</div>");
        }
        String cards = suggestions.stream().map(c -> icard(c, now)).collect(Collectors.joining());
        String activity = loans.isEmpty() ? "<div class=\"sm\">Belum ada aktivitas.</div>" : loans.stream().map(m -> {
            LoanView v = m.view();
            return "<div class=\"row arow\" tabindex=\"0\" role=\"button\" style=\"border-bottom:1px solid var(--ln)\""
                    + go("loan/" + v.loan().id()) + "><div style=\"flex:1\"><b>" + esc(v.item().name()) + "</b><div class=\"sm\">"
                    + (m.iAmOwner() ? "Peminjam: " + esc(v.borrower().firstName()) : "Pemilik: " + esc(v.owner().firstName()))
                    + "</div></div>" + pill(v.loan().status()) + ltm(m.daysLeft()) + "</div>";
        }).collect(Collectors.joining());
        return "<div class=\"g2 rs\" style=\"grid-template-columns:1fr 340px;align-items:start\"><div>"
                + "<h1 style=\"font-size:26px\">Halo " + esc(me.firstName()) + "</h1><div style=\"color:var(--mu);"
                + "margin:2px 0 14px\">Butuh sesuatu hari ini?</div><div class=\"row\" style=\"margin-bottom:18px\" "
                + "data-scope=\"1\"><div class=\"cd\" style=\"flex:1;display:flex;gap:10px;align-items:center;padding:4px 14px\">" + Icons.i("search", 20)
                + "<input class=\"in\" name=\"q\" style=\"background:none\" placeholder=\"Cari barang atau kebutuhan...\" "
                + "data-enter=\"search\"></div><button class=\"btn bb\" style=\"padding:14px 18px\"" + go("ai-search") + ">"
                + bot("width:22px;border-radius:5px") + " AI Search</button></div>"
                + "<h3 style=\"margin-bottom:10px\">Jelajahi kategori</h3><div class=\"g4\" style=\"margin-bottom:24px\">"
                + catHtml + "</div><div class=\"row\" style=\"margin-bottom:10px\"><h3 style=\"flex:1\">Saran untukmu</h3>"
                + "<a" + go("search") + " style=\"cursor:pointer\">Lihat semua " + Icons.i("arrow-right") + "</a></div><div class=\"grid\">" + cards
                + "</div></div><aside style=\"display:flex;flex-direction:column;gap:16px\"><div class=\"cd\">"
                + "<div class=\"sm\">Poin semester ini</div><div style=\"font-size:40px;font-weight:800\">" + semester.points()
                + "</div><div class=\"sm\">" + semester.contributions() + " kontribusi · " + semester.people()
                + " orang berbeda</div><button class=\"btn bo bw bs\" style=\"margin-top:10px\"" + go("score")
                + ">Lihat skor kontribusi</button></div><div class=\"cd\"><h3 style=\"margin-bottom:8px\">Aktivitas terbaru "
                + (incoming > 0 ? "<span class=\"pill pr\">" + incoming + " permintaan masuk</span>" : "") + "</h3>"
                + activity + "<a" + go("activity") + " style=\"display:block;margin-top:10px;cursor:pointer\">"
                + "Semua aktivitas " + Icons.i("arrow-right") + "</a></div><div class=\"cd aub nofx\">" + activeUsers(me, online) + "</div></aside></div>";
    }

    private static String categoryName(String label) {
        for (Category c : Category.values()) {
            if (c.label().equals(label)) {
                return c.name();
            }
        }
        return "";
    }

    public static String activeUsers(User me, List<User> online) {
        String rows = online.stream().limit(4).map(u -> "<div class=\"ur\"><span class=\"uav\">"
                + av(u, 40) + "<i></i></span><span style=\"min-width:0\"><b>" + esc(u.name())
                + (u.id().equals(me.id()) ? " (kamu)" : "") + "</b><span class=\"ust " + (u.isAdmin() ? "ad" : "")
                + "\">" + (u.isAdmin() ? "Admin" : "Mahasiswa") + "</span></span></div>").collect(Collectors.joining());
        return "<h3 style=\"margin-bottom:8px\">Pengguna aktif<span class=\"onc\"><i class=\"od\"></i>" + online.size()
                + "</span></h3>" + (rows.isEmpty() ? "<div class=\"sm\">Tidak ada pengguna aktif.</div>" : rows);
    }

    // ------------------------------------------------------------------ cari

    public static String hd(String title, String extra) {
        return "<div class=\"hd\"><a class=\"bk\"" + act("back", "") + " style=\"color:var(--tx);cursor:pointer\">" + Icons.i("arrow-left", 22) + "</a><h1>"
                + title + "</h1>" + extra + "</div>";
    }

    public static String searchPage(boolean mine, String q, String category, String status, String method, String sort,
            List<ItemCard> results, LocalDateTime now) {
        StringBuilder chips = new StringBuilder();
        chips.append("<span class=\"chip").append(category.isEmpty() ? " on" : "").append("\"")
                .append(act("cat", "")).append(">Semua</span>");
        for (Category c : Category.values()) {
            chips.append("<span class=\"chip").append(c.name().equals(category) ? " on" : "").append("\"")
                    .append(act("cat", c.name())).append(">").append(c.label()).append("</span>");
        }
        String list = results.isEmpty()
                ? "<div class=\"cd c\" style=\"grid-column:1/-1;padding:40px\">Barang <b>\"" + esc(q) + "\"</b> belum ditemukan."
                        + "<div class=\"row\" style=\"justify-content:center;margin-top:14px;flex-wrap:wrap\"><button class=\"btn bb\""
                        + go("ai-search") + ">Cari dengan AI Search</button><button class=\"btn bo\"" + go("add")
                        + ">Tawarkan barang ini</button></div></div>"
                : results.stream().map(c -> icard(c, now)).collect(Collectors.joining());
        return hd(mine ? "Barang saya" : "Cari barang", "") + "<div class=\"g2 rs\" style=\"grid-template-columns:240px 1fr;"
                + "align-items:start\"><aside class=\"cd\" data-scope=\"1\"><label class=\"l\" style=\"margin-top:0\">Kata kunci</label>"
                + "<input class=\"in\" name=\"q\" value=\"" + esc(q) + "\" placeholder=\"Cari barang atau kebutuhan...\" "
                + "data-change=\"filter\" data-enter=\"filter\"><label class=\"l\">Kategori</label><div class=\"chips\" "
                + "style=\"flex-wrap:wrap\">" + chips + "</div><label class=\"l\">Status</label><select class=\"in\" "
                + "name=\"status\" data-change=\"filter\">" + sel(status, "", "Semua status", "TERSEDIA", "Tersedia",
                        "MENUNGGU", "Menunggu", "DIPINJAMKAN", "Dipinjamkan", "DIBERIKAN", "Diberikan")
                + "</select><label class=\"l\">Metode</label><select class=\"in\" name=\"method\" data-change=\"filter\">"
                + sel(method, "", "Semua", "DIPINJAMKAN", "Dipinjamkan", "DIBERIKAN", "Diberikan")
                + "</select><label class=\"l\">Urutkan</label><select class=\"in\" name=\"sort\" data-change=\"filter\">"
                + sel(sort, "TERBARU", "Terbaru", "RATING", "Rating tertinggi", "NAMA", "Nama A–Z")
                + "</select></aside><section><div class=\"sm\" style=\"margin-bottom:10px;font-weight:600\">" + results.size()
                + " barang" + (mine ? "" : " tersedia untuk dijelajahi") + "</div><div class=\"grid\">" + list
                + "</div></section></div>";
    }

    /** Pasangan nilai/label opsi; nilai pertama yang cocok dengan terpilih diberi selected. */
    private static String sel(String selected, String... pairs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pairs.length; i += 2) {
            sb.append("<option value=\"").append(pairs[i]).append("\"").append(pairs[i].equals(selected) ? " selected" : "")
                    .append(">").append(pairs[i + 1]).append("</option>");
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ detail

    public static String detail(ItemDetail d, User me, long likes) {
        Item i = d.card().item();
        User o = d.card().owner();
        boolean mine = i.ownerId().equals(me.id());
        String quality = i.conditionScore() >= 4.5 ? "Sangat Bagus" : "Bagus";
        String hero = i.imagePath() != null
                ? "<img src=\"" + esc(i.imagePath()) + "\" alt=\"" + esc(i.name())
                        + "\" style=\"width:100%;height:100%;object-fit:cover\">"
                : "<span style=\"line-height:1\">" + Icons.category(i.category(), 120) + "</span>";
        String action;
        if (me.isAdmin()) {
            action = i.deleted() ? "<button class=\"btn bg\"" + act("restore", i.id()) + ">Pulihkan barang</button>"
                    : "<button class=\"btn br\"" + act("suspend", i.id()) + ">Tangguhkan barang</button>";
        } else if (mine) {
            action = "<div class=\"row\" style=\"flex-wrap:wrap\"><button class=\"btn bo\"" + go("edit/" + i.id())
                    + ">Ubah</button><button class=\"btn bo\"" + act("toggle", i.id()) + ">"
                    + (i.status() == ItemStatus.TERSEDIA ? "Tandai tidak tersedia" : "Tandai tersedia")
                    + "</button><button class=\"btn br\"" + act("delete", i.id()) + ">Hapus barang</button></div>";
        } else {
            action = "<button class=\"btn bg bw\" style=\"padding:14px;font-size:17px\"" + act("borrow", i.id()) + ">"
                    + (i.isGift() ? "Minta barang" : "Pinjam") + "</button>";
        }
        String likeLine = likes == 0 ? "Jadilah yang pertama menyukai barang ini"
                : (likes >= 3 ? Icons.i("trend") + " Digemari · " : "") + likes + " orang menyukai barang ini";
        return hd(esc(i.name()), "<span class=\"pill pgy\">" + i.category().label() + "</span>")
                + "<div class=\"g2 rs\" style=\"align-items:start;grid-template-columns:1.1fr 1fr\"><div class=\"cd\" "
                + "style=\"padding:12px\"><div style=\"height:min(460px,60vw);border-radius:12px;overflow:hidden;"
                + "background:var(--in);display:flex;align-items:center;justify-content:center;position:relative\">" + hero
                + "<span" + act("favorite", i.id()) + " style=\"position:absolute;right:14px;top:10px;font-size:30px;"
                + "cursor:pointer;color:#f5b400;text-shadow:0 1px 3px rgba(0,0,0,.4)\">" + (d.favorite() ? Icons.filled("star", 30) : Icons.i("star", 30))
                + "</span></div></div><div class=\"cd\"><div class=\"row\"><h2 style=\"flex:1;font-size:28px\">"
                + esc(i.name()) + "</h2><button class=\"btn bo bs\"" + act("share", i.id()) + ">" + Icons.i("link") + " Bagikan</button></div>"
                + "<div style=\"margin:8px 0;font-weight:700\">" + dot(i.status()) + " (" + i.status().label()
                + ") · <span class=\"pill pb\">" + i.method().label() + "</span> · " + d.card().ratingText() + "</div>"
                + (i.deleted() ? "<div class=\"pill pr\" style=\"margin-bottom:8px\">Dihapus/ditangguhkan"
                        + (i.deleteReason() == null ? "" : ": " + esc(i.deleteReason())) + "</div>" : "")
                + (mine || me.isAdmin() ? "" : "<div class=\"row\" style=\"margin:0 0 10px;gap:10px\"><button class=\"btn "
                        + (d.liked() ? "br" : "bo") + " bs\"" + act("like", i.id()) + ">" + (d.liked() ? Icons.filled("heart", 16) + " Disukai" : Icons.i("heart", 16) + " Suka")
                        + "</button><span class=\"sm\">" + likeLine + "</span></div>")
                + (i.recommendedProdi().isEmpty() ? "" : "<div class=\"sm\" style=\"margin-bottom:8px\">Direkomendasikan untuk: "
                        + i.recommendedProdi().stream().map(Tpl::esc).collect(Collectors.joining(", ")) + "</div>")
                + "<div class=\"row\" style=\"margin:14px 0;padding:12px;background:var(--in);border-radius:12px\">" + av(o, 52)
                + "<div style=\"flex:1\"><div class=\"sm\">Pemilik</div><b>" + esc(o.name()) + "</b><div class=\"sm\">"
                + esc(o.prodi()) + " " + esc(o.angkatan()) + "</div></div>"
                + (mine ? "" : "<button class=\"btn bo bs\"" + go("chat/" + o.id()) + ">" + Icons.i("message") + " Chat</button>") + "</div>"
                + "<b>Spesifikasi &amp; Kondisi</b><ul style=\"margin:6px 0 16px;padding-left:20px;line-height:1.7\">"
                + "<li>Kondisi Fisik: " + String.format(Locale.ROOT, "%.1f", i.conditionScore()) + " / 5.0 (" + quality
                + ")</li>" + (i.isGift() ? "" : "<li>Batas Peminjaman: Maksimal " + i.maxDays() + " Hari</li>")
                + "<li>Deskripsi: " + esc(i.description()) + "</li></ul>" + action + "</div></div>";
    }

    // ------------------------------------------------------------------ aktivitas

    /**
     * Halaman Aktivitas. Tab: Semua, Pinjaman saya, Permintaan masuk, Barang saya (daftar barang milik pengguna
     * beserta statusnya), dan Selesai (transaksi yang sudah selesai beserta poin kontribusinya).
     */
    public static String activity(String tab, String category, List<LoanView> rows, List<OwnedItem> owned,
            Map<Integer, ContributionLog> points, int pendingIncoming, Integer me,
            java.util.function.Function<LoanView, Integer> daysLeft, LocalDate today) {
        String[][] tabs = {{"all", "Semua"}, {"mine", "Pinjaman saya"}, {"in", "Permintaan masuk"},
            {"items", "Barang saya"}, {"done", "Selesai"}};
        StringBuilder head = new StringBuilder();
        for (String[] t : tabs) {
            head.append("<span class=\"chip ").append(t[0].equals(tab) ? "on" : "").append("\"").append(act("tab", t[0]))
                    .append(">").append(t[1])
                    .append("in".equals(t[0]) && pendingIncoming > 0 ? "<i class=\"nb2\">" + pendingIncoming + "</i>" : "")
                    .append("</span>");
        }
        StringBuilder cats = new StringBuilder("<span class=\"chip " + (category.isEmpty() ? "on" : "") + "\""
                + act("acat", "") + ">Semua</span>");
        for (Category c : Category.values()) {
            cats.append("<span class=\"chip ").append(c.name().equals(category) ? "on" : "").append("\"")
                    .append(act("acat", c.name())).append(">").append(c.label()).append("</span>");
        }
        String intro = switch (tab) {
            case "items" -> "Kelola barang yang kamu bagikan dan pantau statusnya.";
            case "done" -> "Riwayat transaksi yang sudah selesai beserta poin kontribusinya.";
            default -> "Pantau permintaan dan transaksi barangmu.";
        };
        String body = "items".equals(tab) ? ownedPanel(owned, daysLeft) : loanList(tab, rows, points, me, daysLeft, today);
        return hd("Aktivitas saya", "") + "<div class=\"sm\" style=\"margin:-8px 0 12px;font-size:14px\">" + intro
                + "</div><div class=\"row\" style=\"flex-wrap:wrap;margin-bottom:12px\">" + head
                + "<span style=\"flex:1\"></span><div class=\"chips\">" + cats + "</div></div>" + body;
    }

    private static String loanList(String tab, List<LoanView> rows, Map<Integer, ContributionLog> points, Integer me,
            java.util.function.Function<LoanView, Integer> daysLeft, LocalDate today) {
        StringBuilder list = new StringBuilder();
        LocalDate last = null;
        boolean done = "done".equals(tab);
        for (LoanView v : rows) {
            LocalDate day = done && v.loan().returnedDate() != null ? v.loan().returnedDate() : v.loan().requestDate();
            if (!day.equals(last)) {
                list.append("<h3 style=\"margin:18px 0 8px;font-size:15px;color:var(--mu)\">")
                        .append(day.equals(today) && !done ? "Aktivitas terbaru" : Formatters.dayLabel(day, today))
                        .append("</h3>");
                last = day;
            }
            list.append(done ? doneRow(v, me, points.get(v.loan().id())) : activityRow(v, me, daysLeft.apply(v)));
        }
        if (rows.isEmpty()) {
            list.append("<div class=\"cd c sm\" style=\"padding:40px\">")
                    .append(done ? "Belum ada transaksi yang selesai." : "Belum ada aktivitas.").append("</div>");
        }
        return list.toString();
    }

    /** Baris transaksi selesai: poin untuk pemilik, rating untuk peminjam. */
    private static String doneRow(LoanView v, Integer me, ContributionLog log) {
        boolean own = v.loan().ownerId().equals(me);
        String result;
        if (own) {
            int pts = log == null ? 0 : log.points();
            String why = log == null ? "" : log.tag() == ContributionTag.KE_N_KALI
                    ? String.format(log.tag().label(), log.sequence()) : log.tag().label();
            result = pts > 0 ? "<span class=\"pill pg\">+" + pts + " poin</span>"
                    : "<span class=\"pill pb\">Tanpa poin" + (why.isEmpty() ? "" : " · " + esc(why)) + "</span>";
        } else if (v.rating() != null) {
            result = "<span class=\"pill pgy\">" + Icons.filled("star", 13) + " " + v.rating().stars() + "/5</span>";
        } else {
            result = "<button class=\"btn bb bs\"" + go("loan/" + v.loan().id()) + ">Beri rating</button>";
        }
        String when = v.loan().returnedDate() == null ? "" : "Selesai " + Formatters.date(v.loan().returnedDate());
        return "<div class=\"cd row\" style=\"margin-bottom:10px;cursor:pointer;flex-wrap:wrap\"" + go("loan/" + v.loan().id())
                + "><div style=\"width:84px;height:76px;border-radius:10px;overflow:hidden;flex:none\">" + ph(v.item(), 76)
                + "</div><div style=\"flex:1;min-width:160px\"><b style=\"font-size:16px\">" + esc(v.item().name())
                + "</b><div class=\"sm\">" + (own ? "Peminjam: " + esc(v.borrower().name()) + " · saya pemilik"
                        : "Pemilik: " + esc(v.owner().name())) + "</div><div class=\"sm\">" + when + "</div></div>"
                + pill(v.loan().status()) + (v.loan().late() ? "<span class=\"pill pr\">Terlambat</span>" : "")
                + "<div class=\"row\">" + result + "</div></div>";
    }

    /** Ringkasan jumlah barang per status dan daftar barang milik pengguna beserta aksi pengelolaannya. */
    private static String ownedPanel(List<OwnedItem> owned, java.util.function.Function<LoanView, Integer> daysLeft) {
        StringBuilder sum = new StringBuilder("<div class=\"row\" style=\"flex-wrap:wrap;gap:10px;margin-bottom:14px\">");
        sum.append(statBox("Semua barang", owned.size()));
        for (ItemStatus s : ItemStatus.values()) {
            sum.append(statBox(dot(s) + " " + s.label(), owned.stream().filter(o -> o.item().status() == s).count()));
        }
        sum.append("<span style=\"flex:1\"></span><button class=\"btn bg bs\"").append(go("add")).append(">")
                .append(Icons.i("plus")).append(" Tambah barang</button></div>");
        if (owned.isEmpty()) {
            return sum + "<div class=\"cd c sm\" style=\"padding:40px\">Belum ada barang yang kamu bagikan.</div>";
        }
        StringBuilder list = new StringBuilder();
        for (OwnedItem o : owned) {
            list.append(ownedRow(o, daysLeft));
        }
        return sum.toString() + list;
    }

    private static String statBox(String label, long value) {
        return "<div class=\"cd\" style=\"padding:10px 16px;min-width:118px\"><div class=\"sm\">" + label
                + "</div><b style=\"font-size:22px\">" + value + "</b></div>";
    }

    private static String ownedRow(OwnedItem o, java.util.function.Function<LoanView, Integer> daysLeft) {
        Item i = o.item();
        LoanView cur = o.current();
        boolean borrowed = cur != null && cur.loan().status() == LoanStatus.SEDANG_DIPINJAM;
        String info;
        if (o.pending() > 0) {
            info = o.pending() + " permintaan menunggu keputusanmu"
                    + (o.pendingFirst() == null ? "" : ", terbaru dari " + esc(o.pendingFirst().borrower().firstName()));
        } else if (cur != null) {
            info = borrowed
                    ? "Dipinjam " + esc(cur.borrower().name()) + (cur.loan().endDate() == null ? ""
                            : ", kembali " + Formatters.date(cur.loan().endDate()))
                    : "Disetujui untuk " + esc(cur.borrower().name()) + ", menunggu serah-terima";
        } else {
            info = switch (i.status()) {
                case TERSEDIA -> i.isGift() ? "Siap diberikan" : "Siap dipinjam";
                case MENUNGGU -> "Menunggu proses permintaan";
                case DIPINJAMKAN -> "Ditandai tidak tersedia";
                case DIBERIKAN -> o.lastDone() == null ? "Sudah diberikan" : "Diberikan kepada "
                        + esc(o.lastDone().borrower().name()) + (o.lastDone().loan().returnedDate() == null ? ""
                                : ", " + Formatters.date(o.lastDone().loan().returnedDate()));
            };
        }
        StringBuilder actions = new StringBuilder();
        if (o.pending() > 0 && o.pendingFirst() != null) {
            actions.append("<button class=\"btn bg bs\"").append(go("loan/" + o.pendingFirst().loan().id()))
                    .append(">Tinjau permintaan</button>");
        }
        if (cur != null) {
            actions.append("<button class=\"btn bb bs\"").append(go("loan/" + cur.loan().id())).append(">")
                    .append(borrowed ? "Scan pengembalian" : "Scan serah-terima").append("</button>");
        }
        if (cur == null && o.pending() == 0 && i.status() == ItemStatus.TERSEDIA) {
            actions.append("<button class=\"btn bo bs\"").append(act("toggle", i.id()))
                    .append(">Tandai tidak tersedia</button>");
        } else if (cur == null && o.pending() == 0 && i.status() == ItemStatus.DIPINJAMKAN) {
            actions.append("<button class=\"btn bo bs\"").append(act("toggle", i.id())).append(">Tandai tersedia</button>");
        }
        actions.append("<button class=\"btn bo bs\"").append(go("item/" + i.id())).append(">Detail</button>");
        if (i.status() != ItemStatus.DIBERIKAN) {
            actions.append("<button class=\"btn bo bs\"").append(go("edit/" + i.id())).append(">Ubah</button>");
        }
        String footer = o.completed() == 0 ? "Belum ada transaksi selesai"
                : o.completed() + " transaksi selesai · " + o.points() + " poin";
        return "<div class=\"cd\" style=\"margin-bottom:10px\"><div class=\"row\" style=\"flex-wrap:wrap\">"
                + "<div style=\"width:84px;height:76px;border-radius:10px;overflow:hidden;flex:none;cursor:pointer\""
                + go("item/" + i.id()) + ">" + ph(i, 76) + "</div><div style=\"flex:1;min-width:200px\"><b style=\"font-size:16px\">"
                + esc(i.name()) + "</b><div class=\"sm\">" + i.category().label() + " · " + i.method().label()
                + "</div><div style=\"margin-top:4px;font-weight:600;font-size:13px\">" + dot(i.status()) + " "
                + i.status().label() + "</div><div class=\"sm\" style=\"margin-top:2px\">" + info + "</div></div>"
                + (borrowed ? ltm(daysLeft.apply(cur)) : "") + "<div class=\"row\" style=\"flex-wrap:wrap\">" + actions
                + "</div></div><div class=\"sm\" style=\"margin-top:8px;padding-top:8px;border-top:1px solid var(--ln)\">"
                + footer + "</div></div>";
    }

    private static String activityRow(LoanView v, Integer me, Integer daysLeft) {
        boolean own = v.loan().ownerId().equals(me);
        String actions = "";
        LoanStatus s = v.loan().status();
        if (s == LoanStatus.MENUNGGU_PERSETUJUAN && own) {
            actions = "<button class=\"btn bg bs\"" + act("approve", v.loan().id()) + ">Setujui</button><button class=\"btn br bs\""
                    + act("reject", v.loan().id()) + ">Tolak</button>";
        } else if (s == LoanStatus.MENUNGGU_PERSETUJUAN || s == LoanStatus.DISETUJUI || s == LoanStatus.SEDANG_DIPINJAM) {
            actions = "<button class=\"btn " + (own && s != LoanStatus.MENUNGGU_PERSETUJUAN ? "bb" : "bo") + " bs\""
                    + go("loan/" + v.loan().id()) + ">" + (own ? (s == LoanStatus.DISETUJUI ? "Scan serah-terima"
                            : s == LoanStatus.SEDANG_DIPINJAM ? "Scan pengembalian" : "Buka") : "Lihat QR") + "</button>";
        }
        return "<div class=\"cd row\" style=\"margin-bottom:10px;cursor:pointer;flex-wrap:wrap\"" + go("loan/" + v.loan().id())
                + "><div style=\"width:84px;height:76px;border-radius:10px;overflow:hidden;flex:none\">" + ph(v.item(), 76)
                + "</div><div style=\"flex:1;min-width:160px\"><b style=\"font-size:16px\">" + esc(v.item().name())
                + "</b><div class=\"sm\">" + (own ? "Peminjam: " + esc(v.borrower().name()) + " · saya pemilik"
                        : "Pemilik: " + esc(v.owner().name())) + "</div><div class=\"sm\">"
                + Formatters.date(v.loan().requestDate()) + "</div></div>" + pill(s) + ltm(daysLeft)
                + "<div class=\"row\">" + actions + "</div></div>";
    }

    /** Nama kategori tanpa dipengaruhi huruf besar/kecil untuk parameter URL. */
    public static Category categoryOf(String name) {
        for (Category c : Category.values()) {
            if (c.name().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }
}
