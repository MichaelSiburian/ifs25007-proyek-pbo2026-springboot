package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.AiSearchCommand;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.Recommendation;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI Search dengan tiga layar seperti prototipe: isian kebutuhan (R.aiin), proses (R.aiproc), dan hasil
 * (R.airesult). Pencarian tetap memakai AiSearchUseCase secara asinkron; hasil bisa disimpan ke riwayat.
 */
@Route(value = "ai-search", layout = MainLayout.class)
@PageTitle("AI Search | DelShare")
public class AiSearchView extends HtmlPage {

    static final List<String> COURSES = List.of("AOK", "JARKOM", "Kalkulus", "Fisika Dasar", "Basis Data",
            "Pemrograman", "Statistika", "Algoritma", "Sistem Digital");
    /** Lama minimum layar proses agar animasi langkah prototipe sempat terlihat. */
    private static final long MIN_PROCESS_MS = 4800;

    private final AiSearchUseCase ai;
    private final AuthSession session;
    private AiSearchCommand lastCommand;
    private List<Recommendation> lastResult = List.of();
    private boolean saved;
    private int run;

    public AiSearchView(AiSearchUseCase ai, AuthSession session) {
        this.ai = ai;
        this.session = session;
        showInput();
    }

    private void showInput() {
        render(TplAi.input(session.user(), RegisterView.PRODI, RegisterView.ANGKATAN, COURSES, lastCommand,
                ai.history(session.user().id()), LocalDate.now()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        switch (action) {
            case "run" -> start(form);
            case "cancel", "edit" -> {
                run++;
                showInput();
            }
            case "again" -> launch(lastCommand);
            case "save" -> {
                ai.save(session.user().id(), lastCommand, lastResult);
                saved = true;
                Ui.ok("Hasil disimpan.");
                render(TplAi.result(lastCommand, lastResult, true));
            }
            default -> {
                // aksi tidak dikenal diabaikan
            }
        }
    }

    private void start(Map<String, String> form) {
        String prodi = form.getOrDefault("prodi", "");
        String angkatan = form.getOrDefault("angkatan", "");
        String mk = form.getOrDefault("mk", "");
        List<String> courses = mk.isBlank() ? List.of() : new ArrayList<>(Arrays.asList(mk.split("\\|")));
        String when = form.getOrDefault("when", "");
        LocalDate date = BorrowView.date(form.get("wdate"));
        if (date != null) {
            when = Formatters.date(date);
        }
        if (prodi.isBlank() || angkatan.isBlank() || courses.isEmpty() || when.isBlank()) {
            inlineError("aie", "Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.");
            return;
        }
        launch(new AiSearchCommand(prodi, angkatan, courses, form.getOrDefault("story", ""), when));
    }

    private void launch(AiSearchCommand cmd) {
        lastCommand = cmd;
        saved = false;
        int token = ++run;
        render(TplAi.process(cmd));
        js("const el = this; [0, 1, 2].forEach((n) => setTimeout(() => { const e = el.querySelector('#s' + n);"
                + " if (e) { e.innerHTML = $0; } }, 1600 * (n + 1)));".replace("$0", "'" + TplAi.OKI.replace("'", "\\'") + "'"));
        Integer userId = session.user().id(); // dibaca di thread permintaan, bukan di thread asinkron
        UI ui = UI.getCurrent();
        int previous = ui.getPollInterval();
        ui.setPollInterval(500);
        long started = System.currentTimeMillis();
        CompletableFuture.supplyAsync(() -> {
            List<Recommendation> r = ai.search(userId, cmd);
            long wait = MIN_PROCESS_MS - (System.currentTimeMillis() - started);
            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            return r;
        }).whenComplete((result, error) -> ui.access(() -> {
            ui.setPollInterval(previous);
            if (token != run) {
                return;
            }
            if (error != null) {
                Throwable cause = error.getCause() == null ? error : error.getCause();
                Ui.error(cause instanceof DomainException ? cause.getMessage() : "AI Search gagal diproses.");
                showInput();
                return;
            }
            lastResult = result;
            render(TplAi.result(cmd, result, saved));
        }));
    }
}
