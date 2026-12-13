package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.act;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.esc;
import static org.delcom.ifs25007springbootdelshare.framework.view.Tpl.hd;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import java.util.List;

/** Markup formulir Tambah/Ubah barang (R.add pada index.html prototipe). */
final class TplForm {

    private TplForm() {
    }

    static String item(Item edit, List<String> prodi) {
        boolean gift = edit == null || edit.method() == ShareMethod.DIBERIKAN;
        String photo = edit != null && edit.imagePath() != null
                ? "<img src=\"" + esc(edit.imagePath()) + "\" alt=\"" + esc(edit.name()) + "\">"
                : "<span style=\"font-size:60px;line-height:1\">" + Icons.i("image", 56) + "</span>Unggah foto";
        StringBuilder cats = new StringBuilder("<option value=\"\">Pilih kategori</option>");
        for (Category c : Category.values()) {
            cats.append("<option value=\"").append(c.name()).append("\"")
                    .append(edit != null && edit.category() == c ? " selected" : "").append(">").append(c.label())
                    .append("</option>");
        }
        StringBuilder names = new StringBuilder();
        for (String n : List.of("Kalkulator", "Buku", "Mouse", "Kabel", "Penggaris", "Payung")) {
            names.append("<option>").append(n).append("</option>");
        }
        List<String> chosen = edit == null ? List.of() : edit.recommendedProdi();
        StringBuilder sheet = new StringBuilder("<div class=\"ov\" id=\"ovpr\" hidden><div class=\"sh\"><h3>Disarankan untuk prodi</h3>");
        for (String p : prodi) {
            sheet.append("<label style=\"display:flex;gap:10px;padding:8px 0\"><input type=\"checkbox\" name=\"prodi\""
                    + " data-multi value=\"").append(esc(p)).append("\"").append(chosen.contains(p) ? " checked" : "")
                    .append(">").append(esc(p)).append("</label>");
        }
        sheet.append("<button class=\"btn bw\" data-toggle=\"ovpr\">Selesai</button></div></div>");
        return hd(edit == null ? "Tambah barang" : "Ubah barang", "") + "<div class=\"g2 rs\" data-scope"
                + " style=\"grid-template-columns:360px 1fr;align-items:start\"><div class=\"cd\"><div class=\"sm\""
                + " style=\"font-size:14px;margin-bottom:10px\">Tawarkan barang yang masih layak digunakan kepada mahasiswa"
                + " lain.</div><div id=\"up\" data-slot=\"img:0\" data-max=\"1280\" style=\"border:2px dashed var(--mu);"
                + "background:var(--in);border-radius:12px;height:260px;display:flex;flex-direction:column;align-items:center;"
                + "justify-content:center;cursor:pointer;overflow:hidden;font-weight:700;gap:8px\">" + photo
                + "</div></div><div class=\"cd\"><label class=\"l\" style=\"margin-top:0\">Nama produk<i>*</i></label>"
                + "<input class=\"in\" name=\"name\" list=\"dl\" placeholder=\"Contoh: Kalkulator\" value=\""
                + esc(edit == null ? "" : edit.name()) + "\"><datalist id=\"dl\">" + names + "</datalist>"
                + "<label class=\"l\">Kategori<i>*</i></label><select class=\"in\" name=\"category\">" + cats + "</select>"
                + "<label class=\"l\">Metode berbagi<i>*</i></label><input type=\"hidden\" name=\"method\" value=\""
                + (gift ? "DIBERIKAN" : "DIPINJAMKAN") + "\"><div class=\"row\">"
                + "<button class=\"btn " + (gift ? "bg" : "bo") + "\" data-pv=\"method\" data-val=\"DIBERIKAN\""
                + " data-cls-on=\"btn bg\" data-cls-off=\"btn bo\">" + Icons.i("gift") + " Berikan</button><button class=\"btn "
                + (gift ? "bo" : "bg") + "\" data-pv=\"method\" data-val=\"DIPINJAMKAN\" data-cls-on=\"btn bg\""
                + " data-cls-off=\"btn bo\">" + Icons.i("clock") + " Pinjamkan</button></div><div class=\"g2\"><div><label class=\"l\">Kondisi fisik"
                + " (1–5)<i>*</i></label><input class=\"in\" type=\"number\" name=\"condition\" min=\"1\" max=\"5\" step=\"0.1\""
                + " value=\"" + (edit == null ? "5" : String.valueOf(edit.conditionScore())) + "\"></div><div><label"
                + " class=\"l\">Batas hari pinjam (1–30)</label><input class=\"in\" type=\"number\" name=\"maxDays\" min=\"1\""
                + " max=\"30\" value=\"" + (edit == null ? "7" : String.valueOf(edit.maxDays())) + "\"></div></div>"
                + "<label class=\"l\">Disarankan untuk prodi <small>(opsional)</small></label><div class=\"in\""
                + " data-toggle=\"ovpr\" data-sum=\"prodi\" data-ph=\"Bisa memilih lebih dari satu\" style=\"cursor:pointer;"
                + "color:var(" + (chosen.isEmpty() ? "--mu" : "--tx") + ")\">" + (chosen.isEmpty()
                        ? "Bisa memilih lebih dari satu" : esc(String.join(", ", chosen))) + "</div>" + sheet
                + "<label class=\"l\">Deskripsi<i>*</i></label><textarea class=\"in\" name=\"description\" rows=\"4\""
                + " placeholder=\"Jelaskan kondisi dan informasi barang...\">" + esc(edit == null ? "" : edit.description())
                + "</textarea><label style=\"display:flex;gap:8px;align-items:center;font-size:13px;margin-top:12px\">"
                + "<input type=\"checkbox\" name=\"agree\"" + " checked>Saya telah membaca dan menyetujui seluruh ketentuan"
                + " dalam panduan.</label><div class=\"er\" id=\"aerr\"></div><div class=\"row\"><button class=\"btn bb\""
                + " style=\"padding:12px 22px\"" + act("save", "") + ">" + (edit == null ? "Publikasikan Produk"
                        : "Simpan perubahan") + "</button>" + (edit == null ? "" : "<button class=\"btn bo\"" + act("back", "")
                        + ">Batal</button>") + "</div></div></div>";
    }
}
