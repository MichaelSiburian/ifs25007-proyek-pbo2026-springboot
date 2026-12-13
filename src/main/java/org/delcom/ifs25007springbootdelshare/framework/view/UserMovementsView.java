package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Admin: pergerakan transaksi pengguna lain (hanya lihat): user-movements/{idPengguna}. */
@Route(value = "user-movements", layout = MainLayout.class)
@PageTitle("Pergerakan Pengguna | DelShare")
public class UserMovementsView extends VerticalLayout implements HasUrlParameter<Integer> {

    private final AdminUseCase admin;
    private final AuthSession session;
    private final ItemUseCase items;
    private final ComboBox<User> user = new ComboBox<>("Pilih pengguna");
    private final Grid<Loan> grid = new Grid<>(Loan.class, false);

    public UserMovementsView(AdminUseCase admin, ItemUseCase items, AuthSession session) {
        this.admin = admin;
        this.items = items;
        this.session = session;
        addClassName("ds-page");
        user.setItems(admin.students(session.user().id()));
        user.setItemLabelGenerator(u -> u.name() + " (" + u.nim() + ")");
        user.setWidth("360px");
        user.addValueChangeListener(e -> show(e.getValue()));
        grid.addColumn(l -> itemOf(l).name()).setHeader("Barang").setAutoWidth(true);
        grid.addColumn(l -> l.status().label()).setHeader("Status");
        grid.addColumn(l -> Formatters.date(l.requestDate())).setHeader("Diajukan");
        grid.addColumn(l -> Formatters.date(l.startDate()) + " – " + Formatters.date(l.endDate())).setHeader("Periode");
        grid.addColumn(l -> l.returnedDate() == null ? "-" : Formatters.date(l.returnedDate()) + (l.late() ? " (terlambat)" : ""))
                .setHeader("Dikembalikan");
        add(new PageHeader("Pergerakan Pengguna"), user, grid);
    }

    private org.delcom.ifs25007springbootdelshare.domain.entity.Item itemOf(Loan l) {
        return items.detail(session.user().id(), l.itemId()).card().item();
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer userId) {
        if (userId != null) {
            admin.students(session.user().id()).stream().filter(u -> u.id().equals(userId)).findFirst()
                    .ifPresent(user::setValue);
        }
    }

    private void show(User u) {
        grid.setItems(u == null ? java.util.List.of() : admin.movements(session.user().id(), u.id()));
    }
}
