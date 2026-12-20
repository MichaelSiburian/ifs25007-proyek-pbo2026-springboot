package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemCard;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemFilter;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.SortBy;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.Scope;
import org.delcom.ifs25007springbootdelshare.usecase.ModerationUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.PresenceUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Beranda: dashboard admin, atau (mahasiswa) kartu ringkasan + toolbar cari/filter/urut + tabel barang. */
@Route(value = "items", layout = MainLayout.class)
@PageTitle("Kelola Barang | DelShare")
public class ManageItemsView extends VerticalLayout {

    private final AuthSession session;
    private final ItemUseCase items;
    private final ModerationUseCase moderation;
    private final Grid<ItemCard> grid = new Grid<>(ItemCard.class, false);
    private final TextField keyword = new TextField();
    private final Select<Category> category = new Select<>();
    private final Select<ItemStatus> status = new Select<>();
    private final Select<SortBy> sort = new Select<>();
    private final Checkbox mine = new Checkbox("Barang saya");

    public ManageItemsView(AuthSession session, ItemUseCase items, LoanUseCase loans, AdminUseCase admin,
            PresenceUseCase presence, ContributionUseCase contributions, ModerationUseCase moderation) {
        this.session = session;
        this.items = items;
        this.moderation = moderation;
        addClassName("ds-page");
        User me = session.user();
        buildStudent(me, loans, presence, contributions);
    }

    private static FlexLayout cards(Div... children) {
        FlexLayout row = new FlexLayout(children);
        row.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        row.getStyle().set("gap", "12px");
        return row;
    }

    private static Div stat(String label, long value) {
        Div d = new Div(new H2(String.valueOf(value)), Ui.muted(label));
        d.addClassName("ds-card");
        d.setWidth("170px");
        return d;
    }

    private void buildStudent(User me, LoanUseCase loans, PresenceUseCase presence,
            ContributionUseCase contributions) {
        Div hero = new Div(new H2("Kelola barang saya"), new Paragraph(
                "Tambah, ubah, atau hapus barang. Klik foto untuk memperbesar."));
        hero.addClassName("ds-hero");
        long myItems = items.search(new ItemFilter(null, null, null, null, me.id(), SortBy.TERBARU)).size();
        long available = items.search(new ItemFilter(null, null, ItemStatus.TERSEDIA, null, me.id(), SortBy.TERBARU))
                .size();
        var incoming = loans.activity(me.id(), Scope.INCOMING, null);
        long pending = incoming.stream().filter(v -> v.loan().status() == LoanStatus.MENUNGGU_PERSETUJUAN).count();
        long lentOut = incoming.stream().filter(v -> v.loan().status() == LoanStatus.SEDANG_DIPINJAM).count();
        H1 pageTitle = new H1("Kelola barang saya");
        pageTitle.addClassName("sr-only");
        add(pageTitle, hero, cards(stat("Barang saya", myItems), stat("Tersedia", available), stat("Sedang dipinjam", lentOut),
                stat("Permintaan masuk", pending),
                stat("Poin semester", contributions.score(me.id()).semester().points())));
        if (pending > 0) {
            Button open = new Button(pending + " permintaan menunggu keputusanmu",
                    e -> UI.getCurrent().navigate("activity"));
            open.addThemeVariants(ButtonVariant.LUMO_ERROR);
            add(open);
        }
        add(new H3("Katalog barang"), toolbar(), grid);
        configureGrid(me);
        refresh();
        add(new H3("Sedang aktif di DelShare"), online(me, presence));
    }

    private HorizontalLayout toolbar() {
        keyword.setPlaceholder("Cari nama, kategori, deskripsi");
        keyword.setClearButtonVisible(true);
        keyword.setValueChangeMode(ValueChangeMode.LAZY);
        category.setPlaceholder("Semua kategori");
        category.setItems(Category.values());
        category.setItemLabelGenerator(v -> v == null ? "Semua" : v.label());
        category.setEmptySelectionAllowed(true);
        status.setPlaceholder("Semua status");
        status.setItems(ItemStatus.values());
        status.setItemLabelGenerator(v -> v == null ? "Semua" : v.label());
        status.setEmptySelectionAllowed(true);
        sort.setItems(SortBy.values());
        sort.setItemLabelGenerator(s -> switch (s) {
            case TERBARU -> "Terbaru";
            case RATING -> "Rating tertinggi";
            case NAMA -> "Nama A-Z";
        });
        sort.setValue(SortBy.TERBARU);
        keyword.addValueChangeListener(e -> refresh());
        category.addValueChangeListener(e -> refresh());
        status.addValueChangeListener(e -> refresh());
        sort.addValueChangeListener(e -> refresh());
        mine.addValueChangeListener(e -> refresh());
        Button add = new Button("Tambah barang", e -> openForm(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout bar = new HorizontalLayout(keyword, category, status, sort, mine, add);
        bar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        bar.getStyle().set("flex-wrap", "wrap");
        return bar;
    }

    private void configureGrid(User me) {
        grid.addComponentColumn(c -> thumbnail(c.item())).setHeader("Foto").setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(c -> new Span(c.item().name() + (c.fresh() ? "  BARU" : ""))).setHeader("Nama")
                .setAutoWidth(true);
        grid.addColumn(c -> c.item().category().label()).setHeader("Kategori");
        grid.addComponentColumn(c -> Ui.chip(c.item().status().label(), Ui.itemStatusVariant(c.item().status())))
                .setHeader("Status");
        grid.addColumn(c -> c.item().method().label()).setHeader("Metode");
        grid.addColumn(c -> c.owner().firstName()).setHeader("Pemilik");
        grid.addColumn(ItemCard::ratingText).setHeader("Rating");
        grid.addComponentColumn(c -> actions(c, me)).setHeader("Aksi").setAutoWidth(true);
        grid.setAllRowsVisible(true);
    }

    private static Div thumbnail(Item item) {
        if (item.imagePath() == null) {
            Div d = new Div(new Html("<span>" + Icons.category(item.category(), 32) + "</span>"));
            return d;
        }
        Image img = new Image(item.imagePath(), item.name());
        img.setWidth("48px");
        img.setHeight("48px");
        img.getStyle().set("object-fit", "cover").set("border-radius", "8px").set("cursor", "zoom-in");
        img.addClickListener(e -> new ImagePreviewDialog(item.imagePath(), item.name()).open());
        return new Div(img);
    }

    private HorizontalLayout actions(ItemCard c, User me) {
        Item item = c.item();
        HorizontalLayout row = new HorizontalLayout();
        Button detail = new Button("Detail", e -> UI.getCurrent().navigate("item/" + item.id()));
        row.add(detail);
        if (item.ownerId().equals(me.id())) {
            row.add(new Button("Ubah", e -> openForm(item.id())), new Button("Hapus", e -> confirmDelete(item, me)));
        }
        row.getChildren().forEach(b -> ((Button) b).addThemeVariants(ButtonVariant.LUMO_SMALL));
        return row;
    }

    /** Dialog tambah (itemId null) atau ubah barang. */
    private void openForm(Integer itemId) {
        Dialog dialog = new Dialog();
        dialog.setWidth("min(640px, 95vw)");
        ItemForm form = new ItemForm(items, session, saved -> {
            dialog.close();
            refresh();
        });
        if (itemId != null) {
            form.edit(itemId);
        }
        dialog.add(form);
        dialog.open();
    }

    private void confirmDelete(Item item, User me) {
        ConfirmDialog c = new ConfirmDialog("Hapus " + item.name() + "?",
                "Permintaan yang masih berjalan pada barang ini akan dibatalkan otomatis.", "Hapus", e -> Ui.run(() -> {
                    moderation.removeByOwner(me.id(), item.id());
                    Ui.ok("Barang dihapus.");
                    refresh();
                }));
        c.setCancelable(true);
        c.setConfirmButtonTheme("error primary");
        c.open();
    }

    private void refresh() {
        grid.setItems(items.search(new ItemFilter(keyword.getValue(), category.getValue(), status.getValue(), null,
                mine.getValue() ? session.user().id() : null, sort.getValue())));
    }

    private FlexLayout online(User me, PresenceUseCase presence) {
        FlexLayout online = new FlexLayout();
        online.getStyle().set("gap", "10px");
        online.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        for (User u : presence.online(me.id())) {
            Div chip = new Div(Ui.avatar(u), new Span(u.id().equals(me.id()) ? " Kamu" : " " + u.firstName()));
            chip.addClassName("ds-card");
            chip.getStyle().set("cursor", "text");
            online.add(chip);
        }
        return online;
    }
}
