package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Ubah barang milik sendiri: edit/{id}; tampilan sama dengan Tambah barang. */
@Route(value = "edit", layout = MainLayout.class)
@PageTitle("Ubah Barang | DelShare")
public class EditItemView extends ItemFormPage implements HasUrlParameter<Integer> {

    private final ItemUseCase items;
    private final AuthSession session;

    public EditItemView(ItemUseCase items, AuthSession session) {
        super(items, session);
        this.items = items;
        this.session = session;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer itemId) {
        try {
            Item item = items.detail(session.user().id(), itemId).card().item();
            if (!item.ownerId().equals(session.user().id())) {
                event.forwardTo("");
                return;
            }
            show(item);
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            event.forwardTo("search");
        }
    }
}
