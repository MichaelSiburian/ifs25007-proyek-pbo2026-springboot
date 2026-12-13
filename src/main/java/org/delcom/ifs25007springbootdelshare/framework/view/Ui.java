package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemCard;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.server.StreamResource;
import java.io.ByteArrayInputStream;

/** Pembangun komponen kecil yang dipakai ulang oleh semua tampilan. */
final class Ui {

    private Ui() {}

    /** Menjalankan aksi; kesalahan aturan bisnis ditampilkan sebagai notifikasi merah. */
    static boolean run(Runnable action) {
        try {
            action.run();
            return true;
        } catch (DomainException e) {
            error(e.getMessage());
            return false;
        }
    }

    static void ok(String message) {
        toast(message, false, 3000);
    }

    static void error(String message) {
        toast(message, true, 5000);
    }

    /** Toast bergaya prototipe (kelas .toast) di bagian bawah layar; merah untuk kesalahan. */
    private static void toast(String message, boolean bad, int millis) {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        ui.getElement().executeJs("document.querySelectorAll('.toast').forEach((x) => x.remove());"
                + "const t = document.createElement('div'); t.className = 'toast' + ($1 ? ' tbad' : '');"
                + "t.setAttribute('role', $1 ? 'alert' : 'status'); t.textContent = $0;"
                + "document.body.appendChild(t); setTimeout(() => t.remove(), $2);", message, bad, millis);
    }

    static void go(String path) {
        UI.getCurrent().navigate(path);
    }

    static Span chip(String text, String variant) {
        Span s = new Span(text);
        s.addClassName("ds-chip");
        if (!variant.isEmpty()) {
            s.addClassName(variant);
        }
        return s;
    }

    static Span muted(String text) {
        Span s = new Span(text);
        s.addClassName("ds-muted");
        return s;
    }

    static String itemStatusVariant(ItemStatus s) {
        return switch (s) {
            case TERSEDIA -> "ok";
            case DIBERIKAN -> "bad";
            default -> "warn";
        };
    }

    static String loanStatusVariant(LoanStatus s) {
        return switch (s) {
            case SELESAI, DISETUJUI -> "ok";
            case DITOLAK, DIBATALKAN -> "bad";
            default -> "warn";
        };
    }

    /** Foto barang, atau emoji kategori bila belum ada foto. */
    static Component media(Item item) {
        if (item.imagePath() != null) {
            Image img = new Image(item.imagePath(), item.name());
            img.addClassName("ds-item-img");
            img.getStyle().set("cursor", "zoom-in");
            img.addClickListener(e -> new ImagePreviewDialog(item.imagePath(), item.name()).open());
            return img;
        }
        Div d = new Div(new Html("<span>" + Icons.category(item.category(), 48) + "</span>"));
        d.addClassName("ds-item-emoji");
        return d;
    }

    static Image avatar(User user) {
        Image img = new Image(user.photoPath() == null ? "/icons/logo.png" : user.photoPath(), user.name());
        img.addClassName("ds-avatar");
        return img;
    }

    /** Kartu barang yang membuka halaman detail saat diklik. */
    static Div itemCard(ItemCard c) {
        Item i = c.item();
        Div card = new Div(media(i), new H3(i.name()),
                chip(i.status().label(), itemStatusVariant(i.status())), new Span(" "), chip(i.method().label(), ""),
                new Div(muted(i.category().label() + " · " + c.owner().firstName())),
                new Div(muted(c.ratingText() + (c.fresh() ? " · BARU" : ""))));
        card.addClassName("ds-card");
        card.getStyle().set("cursor", "pointer");
        card.addClickListener(e -> go("item/" + i.id()));
        return card;
    }

    static Image png(byte[] data, String alt, String cssClass) {
        Image img = new Image(new StreamResource("image.png", () -> new ByteArrayInputStream(data)), alt);
        img.addClassName(cssClass);
        return img;
    }

    static String day(java.time.LocalDate d) {
        return Formatters.date(d);
    }

    /** Memberi id pada elemen input asli (slot input) agar mudah diuji otomatis (Lighthouse/Axe/Playwright). */
    static void testId(com.vaadin.flow.component.Component field, String id) {
        field.getElement().executeJs(
                "const f = this; const apply = () => { const i = f.querySelector('input[slot=\"input\"], input, button');"
                        + " if (i) { i.id = $0; } else { setTimeout(apply, 50); } }; apply();",
                id);
    }
}
