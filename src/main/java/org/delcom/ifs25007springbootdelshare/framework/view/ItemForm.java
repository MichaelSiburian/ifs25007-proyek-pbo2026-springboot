package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemCommand;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.function.Consumer;

/** Formulir tambah/ubah barang (dipakai oleh rute add dan edit). */
class ItemForm extends VerticalLayout {

    private final TextField name = new TextField("Nama barang *");
    private final Select<Category> category = new Select<>();
    private final RadioButtonGroup<ShareMethod> method = new RadioButtonGroup<>("Metode berbagi *");
    private final NumberField condition = new NumberField("Kondisi fisik (1-5) *");
    private final IntegerField maxDays = new IntegerField("Batas hari pinjam (1-30)");
    private final TextArea description = new TextArea("Deskripsi *");
    private final MultiSelectComboBox<String> prodi = new MultiSelectComboBox<>("Disarankan untuk prodi");
    private final Checkbox agree = new Checkbox("Barang ini milikku dan layak dipakai orang lain");
    private final PhotoPicker photo = new PhotoPicker("Pilih foto barang", 1);
    private final H2 title = new H2("Bagikan Barang");
    private final Button save = new Button("Publikasikan");
    private final ItemUseCase items;
    private final AuthSession session;
    private final Consumer<Item> onSaved;
    private Integer editingId;

    ItemForm(ItemUseCase items, AuthSession session) {
        this(items, session, null);
    }

    /** onSaved dipanggil setelah berhasil menyimpan (mis. menutup dialog); bila null, membuka detail barang. */
    ItemForm(ItemUseCase items, AuthSession session, Consumer<Item> onSaved) {
        this.items = items;
        this.session = session;
        this.onSaved = onSaved;
        setPadding(false);
        category.setLabel("Kategori *");
        category.setItems(Category.values());
        category.setItemLabelGenerator(c -> c.label());
        method.setItems(ShareMethod.values());
        method.setItemLabelGenerator(ShareMethod::label);
        method.setValue(ShareMethod.DIPINJAMKAN);
        condition.setValue(5.0);
        condition.setMin(1);
        condition.setMax(5);
        condition.setStep(0.1);
        maxDays.setValue(ItemUseCase.DEFAULT_MAX_DAYS);
        maxDays.setMin(1);
        maxDays.setMax(ItemUseCase.LIMIT_MAX_DAYS);
        prodi.setItems(RegisterView.PRODI);
        method.addValueChangeListener(e -> maxDays.setEnabled(e.getValue() == ShareMethod.DIPINJAMKAN));
        description.setWidthFull();
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> submit());
        Button cancel = new Button("Batal", e -> {
            if (onSaved == null) {
                UI.getCurrent().navigate(editingId == null ? "search" : "item/" + editingId);
            } else {
                onSaved.accept(null);
            }
        });
        add(title, new FormLayout(name, category, condition, maxDays), method, description, prodi, photo, agree,
                new HorizontalLayout(save, cancel));
    }

    /** Beralih ke mode ubah dan mengisi formulir dengan data barang. */
    void edit(Integer itemId) {
        Item i = items.detail(session.user().id(), itemId).card().item();
        editingId = itemId;
        title.setText("Ubah Barang");
        save.setText("Simpan perubahan");
        name.setValue(i.name());
        category.setValue(i.category());
        method.setValue(i.method());
        condition.setValue(i.conditionScore());
        maxDays.setValue(i.maxDays());
        description.setValue(i.description());
        prodi.setValue(new HashSet<>(i.recommendedProdi()));
        agree.setValue(true);
    }

    private void submit() {
        Ui.run(() -> {
            ItemCommand cmd = new ItemCommand(name.getValue(), category.getValue(), method.getValue(),
                    condition.getValue() == null ? 0 : condition.getValue(), maxDays.getValue(),
                    description.getValue(), new ArrayList<>(prodi.getValue()), agree.getValue(), photo.first());
            Integer me = session.user().id();
            Item saved = editingId == null ? items.create(me, cmd) : items.update(me, editingId, cmd);
            Ui.ok(editingId == null ? "Barang dipublikasikan." : "Perubahan disimpan.");
            if (onSaved == null) {
                UI.getCurrent().navigate("item/" + saved.id());
            } else {
                onSaved.accept(saved);
            }
        });
    }
}
