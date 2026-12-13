package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemDetail;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ModerationUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Detail barang: tampilan dua kolom seperti prototipe; aksi sesuai peran (peminjam, pemilik, admin). */
@Route(value = "item", layout = MainLayout.class)
@PageTitle("Detail Barang | DelShare")
public class ItemDetailView extends HtmlPage implements HasUrlParameter<Integer> {

    private final ItemUseCase items;
    private final LoanUseCase loans;
    private final ModerationUseCase moderation;
    private final AuthSession session;
    private Integer itemId;

    public ItemDetailView(ItemUseCase items, LoanUseCase loans, ModerationUseCase moderation, AuthSession session) {
        this.items = items;
        this.loans = loans;
        this.moderation = moderation;
        this.session = session;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer id) {
        itemId = id;
        try {
            redraw();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            event.forwardTo("search");
        }
    }

    private void redraw() {
        User me = session.user();
        ItemDetail d = items.detail(me.id(), itemId);
        render(Tpl.detail(d, me, d.card().likes()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        User me = session.user();
        Integer id = Integer.valueOf(arg);
        switch (action) {
            case "like" -> {
                items.toggleLike(me.id(), id);
                redraw();
            }
            case "favorite" -> {
                Ui.ok(items.toggleFavorite(me.id(), id) ? "Ditambahkan ke favorit" : "Dihapus dari favorit");
                redraw();
            }
            case "toggle" -> {
                items.toggleAvailability(me.id(), id);
                Ui.ok("Status barang diperbarui");
                redraw();
            }
            case "share" -> share(id);
            case "borrow" -> borrow(me, id);
            case "delete" -> confirmDelete(me, id);
            case "suspend" -> askReason(me, id);
            case "restore" -> {
                moderation.restore(me.id(), id);
                Ui.ok("Barang dipulihkan.");
                redraw();
            }
            default -> { }
        }
    }

    private void share(Integer id) {
        Item i = items.detail(session.user().id(), id).card().item();
        String text = i.name() + " di DelShare — Share More. Waste Less.";
        getElement().executeJs("navigator.clipboard && navigator.clipboard.writeText($0)", text);
        Ui.ok("Teks barang disalin");
    }

    private void borrow(User me, Integer id) {
        Item item = loans.checkRequestable(me.id(), id);
        if (item.status() == ItemStatus.DIPINJAMKAN) {
            ConfirmDialog c = new ConfirmDialog("Barang sedang dipinjam",
                    "Barang sedang dipinjam. Tetap ajukan permintaan untuk antrean?", "Ajukan",
                    e -> UI.getCurrent().navigate("borrow/" + id));
            c.setCancelable(true);
            c.open();
        } else {
            UI.getCurrent().navigate("borrow/" + id);
        }
    }

    private void confirmDelete(User me, Integer id) {
        ConfirmDialog c = new ConfirmDialog("Hapus barang?", "Hapus barang ini dari DelShare?", "Hapus", e -> Ui.run(() -> {
            moderation.removeByOwner(me.id(), id);
            Ui.ok("Barang dihapus");
            UI.getCurrent().navigate("search?mine=1");
        }));
        c.setCancelable(true);
        c.setConfirmButtonTheme("error primary");
        c.open();
    }

    private void askReason(User me, Integer id) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Tangguhkan barang");
        TextField reason = new TextField("Alasan (wajib)");
        reason.setWidth("340px");
        Button ok = new Button("Tangguhkan", e -> {
            if (Ui.run(() -> moderation.removeByAdmin(me.id(), id, reason.getValue()))) {
                dialog.close();
                Ui.ok("Barang ditangguhkan.");
                redraw();
            }
        });
        ok.addThemeVariants(ButtonVariant.LUMO_ERROR);
        dialog.add(reason);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), ok);
        dialog.open();
    }
}
