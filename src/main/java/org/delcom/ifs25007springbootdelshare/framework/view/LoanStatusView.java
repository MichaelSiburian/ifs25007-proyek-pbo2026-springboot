package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.CheckPhase;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionLevel;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IQrCodeGenerator;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ConditionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanCodes;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.LoanView;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.ScanMode;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/**
 * Status transaksi, QR serah-terima/pengembalian, pemindai, cek kondisi, dan rating: loan/{id}.
 * Tampilan mengikuti halaman status, ret, scan, cond, dan done pada index.html prototipe; logika
 * (persetujuan, pembatalan, konfirmasi QR, pemeriksaan kondisi, rating) tetap memakai LoanUseCase dan
 * ConditionUseCase yang sama seperti sebelumnya.
 */
@Route(value = "loan", layout = MainLayout.class)
@PageTitle("Status Transaksi | DelShare")
public class LoanStatusView extends HtmlPage implements HasUrlParameter<Integer> {

    private final LoanUseCase loans;
    private final ConditionUseCase conditions;
    private final IQrCodeGenerator qr;
    private final AuthSession session;
    private final boolean demoScan;
    private Integer loanId;
    /** Sub-tampilan: "main", "scan", atau "cond". */
    private String mode = "main";
    private ScanMode scanMode = ScanMode.PICKUP;
    private CheckPhase phase = CheckPhase.OUT;
    private boolean justPicked;

    public LoanStatusView(LoanUseCase loans, ConditionUseCase conditions, IQrCodeGenerator qr, AuthSession session,
            @org.springframework.beans.factory.annotation.Value("${app.demo-login:false}") boolean demoScan) {
        this.loans = loans;
        this.conditions = conditions;
        this.qr = qr;
        this.session = session;
        this.demoScan = demoScan;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer id) {
        loanId = id;
        mode = "main";
        justPicked = false;
        try {
            redraw();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            event.forwardTo("activity");
        }
    }

    private void redraw() {
        LoanView v = loans.detail(session.user().id(), loanId);
        Loan l = v.loan();
        switch (mode) {
            case "scan" -> render(Tpl2.scan(v, scanMode, scanMode == ScanMode.RETURN ? LoanCodes.returnCode(l)
                    : LoanCodes.itemCode(v.item()), demoScan));
            case "cond" -> {
                clearUploads("cp:");
                render(Tpl2.cond(v, phase, conditions.find(l.id(), phase)));
            }
            default -> {
                byte[] png = null;
                boolean borrower = l.borrowerId().equals(session.user().id());
                if (borrower && l.status() == LoanStatus.DISETUJUI) {
                    png = qr.png(LoanCodes.pickupPayload(l, v.item()), 480);
                } else if (borrower && l.status() == LoanStatus.SEDANG_DIPINJAM) {
                    png = qr.png(LoanCodes.returnPayload(l), 480);
                }
                render(Tpl2.loan(v, session.user(), loans.daysLeft(l), png, justPicked));
            }
        }
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        switch (action) {
            case "approve" -> {
                loans.decide(me, loanId, true);
                Ui.ok("Permintaan disetujui.");
                show("main");
            }
            case "reject" -> {
                loans.decide(me, loanId, false);
                Ui.ok("Permintaan ditolak.");
                show("main");
            }
            case "cancel" -> {
                loans.cancel(me, loanId);
                Ui.ok("Permintaan dibatalkan");
                show("main");
            }
            case "scan" -> {
                scanMode = ScanMode.valueOf(arg);
                show("scan");
            }
            case "confirm" -> {
                ScanMode m = ScanMode.valueOf(arg);
                String code = form.getOrDefault("code", "").trim();
                if (code.isEmpty()) {
                    inlineError("ser", "Pindai atau masukkan kode QR terlebih dahulu.");
                    return;
                }
                try {
                    var r = loans.confirm(me, loanId, m, code);
                    justPicked = m == ScanMode.PICKUP;
                    show("main");
                    if (m == ScanMode.RETURN) {
                        Ui.ok(r.points() > 0 ? "+" + r.points() + " poin ditambahkan ke skor kontribusimu"
                                : "Transaksi tercatat (0 poin sesuai aturan)");
                    }
                } catch (DomainException e) {
                    inlineError("ser", e.getMessage());
                }
            }
            case "cond" -> {
                phase = CheckPhase.valueOf(arg);
                show("cond");
            }
            case "saveCond" -> {
                CheckPhase ph = CheckPhase.valueOf(arg);
                String lv = form.getOrDefault("level", "");
                try {
                    String msg = conditions.save(me, loanId, ph, lv.isBlank() ? null : ConditionLevel.valueOf(lv),
                            form.get("note"), uploads("cp:"));
                    Ui.ok(msg);
                    show("main");
                } catch (DomainException e) {
                    inlineError("cer", e.getMessage());
                }
            }
            case "rate" -> {
                loans.rate(me, loanId, Integer.parseInt(form.getOrDefault("stars", "5")));
                Ui.ok("Terima kasih atas ratingmu.");
                show("main");
            }
            case "main" -> show("main");
            default -> {
                // aksi tidak dikenal diabaikan
            }
        }
    }

    private void show(String next) {
        if (!"main".equals(next)) {
            justPicked = false;
        }
        mode = next;
        redraw();
        js("window.scrollTo(0, 0)");
    }

}
