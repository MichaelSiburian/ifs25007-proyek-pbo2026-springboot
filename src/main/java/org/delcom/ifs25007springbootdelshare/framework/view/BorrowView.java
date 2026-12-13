package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.BorrowCommand;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/** Formulir pengajuan pinjam/minta barang (R.borrow prototipe): borrow/{idBarang}. */
@Route(value = "borrow", layout = MainLayout.class)
@PageTitle("Ajukan Peminjaman | DelShare")
public class BorrowView extends HtmlPage implements HasUrlParameter<Integer> {

    private final LoanUseCase loans;
    private final ItemUseCase items;
    private final AuthSession session;

    public BorrowView(LoanUseCase loans, ItemUseCase items, AuthSession session) {
        this.loans = loans;
        this.items = items;
        this.session = session;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer itemId) {
        User me = session.user();
        Item item;
        try {
            item = loans.checkRequestable(me.id(), itemId);
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            event.forwardTo("search");
            return;
        }
        User owner = items.card(item).owner();
        render(Tpl2.borrow(item, owner, me, RegisterView.PRODI, RegisterView.ANGKATAN, LocalDate.now()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if (!"submit".equals(action)) {
            return;
        }
        try {
            var loan = loans.request(session.user().id(), new BorrowCommand(Integer.valueOf(arg), form.get("name"),
                    form.get("nim"), form.get("prodi"), form.get("angkatan"), form.get("wa"), date(form.get("start")),
                    date(form.get("end"))));
            Ui.ok("Pengajuan terkirim. Menunggu persetujuan pemilik.");
            UI.getCurrent().navigate("loan/" + loan.id());
        } catch (DomainException e) {
            inlineError("berr", e.getMessage());
        }
    }

    static LocalDate date(String v) {
        if (v == null || v.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
