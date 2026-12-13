package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionLog;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.LoanView;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.OwnedItem;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.Scope;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Aktivitas: semua transaksi, pinjaman saya, permintaan masuk, daftar barang milik pengguna (dengan status dan
 * aksi pengelolaan), dan transaksi yang sudah selesai beserta poinnya.
 */
@Route(value = "activity", layout = MainLayout.class)
@PageTitle("Aktivitas | DelShare")
public class ActivityView extends HtmlPage {

    private final LoanUseCase loans;
    private final ItemUseCase items;
    private final ContributionUseCase contributions;
    private final AuthSession session;
    private String tab = "all";
    private String category = "";

    public ActivityView(LoanUseCase loans, ItemUseCase items, ContributionUseCase contributions,
            AuthSession session) {
        this.loans = loans;
        this.items = items;
        this.contributions = contributions;
        this.session = session;
        redraw();
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        switch (action) {
            case "tab" -> tab = arg;
            case "acat" -> category = arg;
            case "approve" -> {
                loans.decide(me, Integer.valueOf(arg), true);
                Ui.ok("Permintaan disetujui");
            }
            case "reject" -> {
                loans.decide(me, Integer.valueOf(arg), false);
                Ui.ok("Permintaan ditolak");
            }
            case "toggle" -> {
                var item = items.toggleAvailability(me, Integer.valueOf(arg));
                Ui.ok(item.status() == ItemStatus.TERSEDIA ? "Barang ditandai tersedia."
                        : "Barang ditandai tidak tersedia.");
            }
            default -> {
                return;
            }
        }
        redraw();
    }

    private void redraw() {
        Integer me = session.user().id();
        Scope scope = switch (tab) {
            case "mine" -> Scope.MINE;
            case "in" -> Scope.INCOMING;
            case "done" -> Scope.DONE;
            default -> Scope.ALL;
        };
        Category cat = Tpl.categoryOf(category);
        boolean ownedTab = "items".equals(tab);
        List<LoanView> rows = ownedTab ? List.of() : loans.activity(me, scope, cat);
        List<OwnedItem> owned = ownedTab ? loans.ownedItems(me, cat) : List.of();
        Map<Integer, ContributionLog> points = "done".equals(tab) ? contributions.logsByLoan(me) : Map.of();
        int pendingIncoming = (int) loans.activity(me, Scope.INCOMING, null).stream()
                .filter(v -> v.loan().status() == LoanStatus.MENUNGGU_PERSETUJUAN).count();
        render(Tpl.activity(tab, category, rows, owned, points, pendingIncoming, me, v -> loans.daysLeft(v.loan()),
                LocalDate.now()));
    }
}
