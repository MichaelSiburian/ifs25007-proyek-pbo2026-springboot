package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemCommand;
import com.vaadin.flow.component.UI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Dasar halaman Tambah/Ubah barang: tampilan R.add prototipe, logika tetap ItemUseCase. */
abstract class ItemFormPage extends HtmlPage {

    private final ItemUseCase items;
    private final AuthSession session;
    private Integer editingId;

    ItemFormPage(ItemUseCase items, AuthSession session) {
        this.items = items;
        this.session = session;
    }

    protected void show(Item edit) {
        editingId = edit == null ? null : edit.id();
        clearUploads("img:");
        render(TplForm.item(edit, RegisterView.PRODI));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if (!"save".equals(action)) {
            return;
        }
        String cat = form.getOrDefault("category", "");
        if (form.getOrDefault("name", "").isBlank() || cat.isBlank() || form.getOrDefault("description", "").isBlank()) {
            inlineError("aerr", "Nama produk, kategori, dan deskripsi wajib diisi.");
            return;
        }
        if (!flag(form, "agree")) {
            inlineError("aerr", "Kamu harus menyetujui ketentuan panduan.");
            return;
        }
        try {
            String prodi = form.getOrDefault("prodi", "");
            List<String> chosen = prodi.isBlank() ? new ArrayList<>() : new ArrayList<>(List.of(prodi.split("\\|")));
            List<org.delcom.ifs25007springbootdelshare.usecase.Upload> img = uploads("img:");
            ItemCommand cmd = new ItemCommand(form.get("name"), Category.valueOf(cat),
                    ShareMethod.valueOf(form.getOrDefault("method", "DIBERIKAN")), number(form.get("condition"), 5.0),
                    (int) number(form.get("maxDays"), ItemUseCase.DEFAULT_MAX_DAYS), form.get("description"), chosen, true,
                    img.isEmpty() ? null : img.get(0));
            Integer me = session.user().id();
            Item saved = editingId == null ? items.create(me, cmd) : items.update(me, editingId, cmd);
            Ui.ok(editingId == null ? "Produk berhasil dipublikasikan dan tampil di Beranda" : "Perubahan disimpan.");
            UI.getCurrent().navigate(editingId == null ? "" : "item/" + saved.id());
        } catch (DomainException e) {
            inlineError("aerr", e.getMessage());
        }
    }

    private static double number(String v, double fallback) {
        try {
            return v == null || v.isBlank() ? fallback : Double.parseDouble(v.replace(',', '.'));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
