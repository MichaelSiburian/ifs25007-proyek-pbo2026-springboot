package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.academic.ClasspathCurriculumCatalog;
import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AcademicContext;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.AiSearchCommand;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.Recommendation;
import org.delcom.ifs25007springbootdelshare.usecase.Semester;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;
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
    /** Label wajib untuk hasil yang disusun model; ketersediaan barang tetap dari database DelShare. */
    private static final String AI_NOTE = "<div class=\"sm c\" style=\"margin:14px 0\">Saran AI, bukan data resmi."
            + " Ketersediaan barang diperiksa dari data DelShare.</div>";
    /** Lama minimum layar proses agar animasi langkah prototipe sempat terlihat. */
    private static final long MIN_PROCESS_MS = 4800;

    private final AiSearchUseCase ai;
    private final AuthSession session;
    private final AcademicContext academic;
    private String sem = "";
    private AiSearchCommand lastCommand;
    private List<Recommendation> lastResult = List.of();
    private boolean saved;
    private int run;

    public AiSearchView(AiSearchUseCase ai, AuthSession session) {
        this(ai, session, new AcademicContext(ClasspathCurriculumCatalog.bundled()));
    }

    @Autowired
    public AiSearchView(AiSearchUseCase ai, AuthSession session, AcademicContext academic) {
        this.ai = ai;
        this.session = session;
        this.academic = academic;
        showInput();
    }

    private void showInput() {
        showInput(lastCommand);
    }

    /**
     * Mata kuliah berasal dari data kurikulum prodi + semester (sesuai angkatan atau pilihan manual); bila data tidak
     * ada, daftar bawaan lama dipakai dan alasannya ditampilkan. Pilihan di formulir tidak mengubah profil pengguna.
     */
    private void showInput(AiSearchCommand prefill) {
        User me = session.user();
        String prodi = prefill == null ? me.prodi() : prefill.prodi();
        String angkatan = prefill == null ? me.angkatan() : prefill.angkatan();
        int number = sem.isBlank() ? Semester.of(LocalDate.now()).numberFor(angkatan) : semesterNumber(sem);
        AcademicContext.Result r = sem.isBlank()
                ? academic.forStudent(prodi, angkatan != null && angkatan.matches("\\d{4}") ? Integer.parseInt(angkatan) : 0,
                        number)
                : academic.manual(prodi, number);
        List<String> courses = r.available() ? r.courseNames() : COURSES;
        String note = r.available()
                ? "Mata kuliah semester " + number + " dari data kurikulum" + (r.curriculumYear() > 0
                        ? " " + r.curriculumYear() : "") + "."
                : r.message() + " Memakai daftar mata kuliah bawaan.";
        AiSearchCommand shown = prefill == null ? null : new AiSearchCommand(prefill.prodi(), prefill.angkatan(),
                prefill.courses().stream().filter(courses::contains).toList(), prefill.story(), prefill.neededWhen());
        render(TplAi.input(me, RegisterView.PRODI, RegisterView.ANGKATAN, courses, shown,
                ai.history(me.id()), LocalDate.now(), note, sem));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        switch (action) {
            case "run" -> start(form);
            case "ctx" -> reload(form);
            case "cancel", "edit" -> {
                run++;
                showInput();
            }
            case "again" -> launch(lastCommand);
            case "save" -> {
                ai.save(session.user().id(), lastCommand, lastResult);
                saved = true;
                Ui.ok("Hasil disimpan.");
                render(TplAi.result(lastCommand, lastResult, true) + AI_NOTE);
            }
            default -> {
                // aksi tidak dikenal diabaikan
            }
        }
    }

    private static int semesterNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Memuat ulang daftar mata kuliah untuk prodi, angkatan, dan semester yang dipilih; isian lain dipertahankan. */
    private void reload(Map<String, String> form) {
        String prodi = form.getOrDefault("prodi", "");
        String angkatan = form.getOrDefault("angkatan", "");
        if (prodi.isBlank() || angkatan.isBlank()) {
            inlineError("aie", "Pilih program studi dan angkatan terlebih dahulu.");
            return;
        }
        sem = form.getOrDefault("sem", "");
        String mk = form.getOrDefault("mk", "");
        List<String> chosen = mk.isBlank() ? List.of() : new ArrayList<>(Arrays.asList(mk.split("\\|")));
        showInput(new AiSearchCommand(prodi, angkatan, chosen, form.getOrDefault("story", ""),
                form.getOrDefault("when", "")));
    }

    private void start(Map<String, String> form) {
        sem = form.getOrDefault("sem", "");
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
            render(TplAi.result(cmd, result, saved) + AI_NOTE);
        }));
    }
}
