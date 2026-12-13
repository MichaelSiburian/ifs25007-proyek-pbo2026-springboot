package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Tambah barang baru (R.add prototipe). */
@Route(value = "add", layout = MainLayout.class)
@PageTitle("Tambah Barang | DelShare")
public class AddItemView extends ItemFormPage {

    public AddItemView(ItemUseCase items, AuthSession session) {
        super(items, session);
        show(null);
    }
}
