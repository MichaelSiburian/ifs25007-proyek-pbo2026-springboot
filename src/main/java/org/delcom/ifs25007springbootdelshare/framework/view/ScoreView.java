package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;

/** Skor kontribusi dan rincian terbaru (R.score prototipe). */
@Route(value = "score", layout = MainLayout.class)
@PageTitle("Skor Kontribusi | DelShare")
public class ScoreView extends HtmlPage {

    public ScoreView(ContributionUseCase contributions, AuthSession session) {
        render(TplMisc.score(contributions.score(session.user().id())));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi
    }
}
