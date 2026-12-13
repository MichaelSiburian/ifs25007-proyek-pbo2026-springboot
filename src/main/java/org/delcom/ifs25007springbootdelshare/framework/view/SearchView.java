package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.ItemFilter;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.SortBy;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDateTime;
import java.util.Map;

/** Cari barang: panel filter di kiri dan kartu barang di kanan (tampilan prototipe). */
@Route(value = "search", layout = MainLayout.class)
@PageTitle("Cari Barang | DelShare")
public class SearchView extends HtmlPage implements HasUrlParameter<String> {

    private final ItemUseCase items;
    private final AuthSession session;
    private String q = "";
    private String category = "";
    private String status = "";
    private String method = "";
    private String sort = "TERBARU";
    private boolean mine;

    public SearchView(ItemUseCase items, AuthSession session) {
        this.items = items;
        this.session = session;
        redraw();
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {
        var params = event.getLocation().getQueryParameters().getParameters();
        q = first(params.get("q"));
        Category c = Tpl.categoryOf(first(params.get("category")));
        category = c == null ? "" : c.name();
        mine = "1".equals(first(params.get("mine")));
        redraw();
    }

    private static String first(java.util.List<String> values) {
        return values == null || values.isEmpty() ? "" : values.get(0);
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        switch (action) {
            case "filter" -> {
                q = form.getOrDefault("q", "").trim();
                status = form.getOrDefault("status", "");
                method = form.getOrDefault("method", "");
                sort = form.getOrDefault("sort", "TERBARU");
            }
            case "cat" -> {
                q = form.getOrDefault("q", q).trim();
                category = arg;
            }
            default -> {
                return;
            }
        }
        redraw();
    }

    private void redraw() {
        Category cat = Tpl.categoryOf(category);
        ItemStatus st = status.isEmpty() ? null : ItemStatus.valueOf(status);
        ShareMethod me = method.isEmpty() ? null : ShareMethod.valueOf(method);
        var results = items.search(new ItemFilter(q, cat, st, me, mine ? session.user().id() : null,
                SortBy.valueOf(sort)));
        render(Tpl.searchPage(mine, q, category, status, method, sort, results, LocalDateTime.now()));
    }
}
