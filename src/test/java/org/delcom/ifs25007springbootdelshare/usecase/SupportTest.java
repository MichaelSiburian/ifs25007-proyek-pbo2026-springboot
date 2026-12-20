package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.msg;
import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.thrown;
import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedSuggestion;
import org.delcom.ifs25007springbootdelshare.usecase.AiSearchUseCase.*;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase.ReportCommand;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class SupportTest {

    private final Fx fx = new Fx();
    private final LocalDate today = LocalDate.now(fx.clock);

    // ---------- kondisi ----------
    @Test
    void conditionSaveAndCompare() {
        Item i = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        Loan l = fx.loan(i, fx.borrower, LoanStatus.SEDANG_DIPINJAM, 0, 1);
        List<Upload> two = List.of(fx.png("a.png"), fx.png("b.png"));
        assertEquals("Pemeriksaan tersimpan. Belum ada foto awal untuk dibandingkan.",
                fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN, ConditionLevel.BAIK, "x", two));
        assertEquals("Pemeriksaan tersimpan.",
                fx.condition.save(fx.owner.id(), l.id(), CheckPhase.OUT, ConditionLevel.BAIK, null, two));
        assertEquals("Kondisi sesuai dengan pemeriksaan awal.",
                fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN, ConditionLevel.BAIK, "ok", two));
        assertTrue(fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN, ConditionLevel.LECET_RINGAN, " ", two)
                .startsWith("Terdeteksi perbedaan: kondisi lecet ringan (awal: baik)"));
        assertEquals(2, fx.checks.findByLoanId(l.id()).size());
        assertEquals(ConditionLevel.LECET_RINGAN, fx.condition.find(l.id(), CheckPhase.IN).orElseThrow().level());
        msg("Unggah minimal 2 foto kondisi barang.", () -> fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN,
                ConditionLevel.BAIK, "", List.of(fx.png("a.png"))));
        msg("Unggah minimal 2 foto kondisi barang.", () -> fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN,
                ConditionLevel.BAIK, "", null));
        msg("Pilih kondisi barang: Baik, Lecet ringan, atau Rusak.",
                () -> fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN, null, "", two));
        thrown(AccessDeniedException.class, () -> fx.condition.save(fx.other.id(), l.id(), CheckPhase.IN, ConditionLevel.BAIK, "", two));
        thrown(EntityNotFoundException.class, () -> fx.condition.save(fx.other.id(), 999, CheckPhase.IN, ConditionLevel.BAIK, "", two));
    }

    // ---------- notifikasi ----------
    @Test
    void notificationFlow() {
        fx.notifier.notify(fx.owner.id(), "A", "a", "x");
        fx.notifier.notify(fx.owner.id(), "B", "b", "x", NotificationAction.CHAT, 5);
        assertEquals(2, fx.notificationUc.unreadCount(fx.owner.id()));
        assertEquals("B", fx.notificationUc.list(fx.owner.id(), false).get(0).title());
        UserNotification opened = fx.notificationUc.open(fx.owner.id(), fx.notificationUc.list(fx.owner.id(), false).get(0).id());
        assertFalse(opened.unread());
        assertEquals(1, fx.notificationUc.list(fx.owner.id(), true).size());
        thrown(AccessDeniedException.class, () -> fx.notificationUc.open(fx.other.id(), opened.id()));
        thrown(EntityNotFoundException.class, () -> fx.notificationUc.open(fx.owner.id(), 999));
        fx.notificationUc.markAllRead(fx.owner.id());
        assertEquals(0, fx.notificationUc.unreadCount(fx.owner.id()));
        assertEquals(2, fx.notificationUc.list(fx.owner.id(), false).size());
    }

    // ---------- pengingat ----------
    @Test
    void remindersSentOnceEach() {
        Item i = fx.item(fx.owner, "Kamera", ShareMethod.DIPINJAMKAN);
        fx.loan(i, fx.borrower, LoanStatus.SEDANG_DIPINJAM, -3, 1);
        fx.loan(i, fx.other, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        fx.loans.save(new Loan(null, i.id(), fx.other.id(), fx.owner.id(), today, LoanStatus.SEDANG_DIPINJAM, null, null,
                null, null, null, false, null, false, false, false, java.time.LocalDateTime.now(fx.clock)));
        assertEquals(1, fx.reminders.run()); // H-1
        assertEquals(0, fx.reminders.run());
        fx.clock.advance(Duration.ofDays(1));
        assertEquals(2, fx.reminders.run()); // hari-H: peminjam + pemilik
        assertEquals(0, fx.reminders.run());
        fx.clock.advance(Duration.ofDays(1));
        assertEquals(2, fx.reminders.run()); // terlambat
        assertEquals(0, fx.reminders.run());
        assertTrue(fx.notes(fx.borrower).stream().anyMatch(n -> n.title().equals("Peminjaman terlambat")));
    }

    // ---------- chat ----------
    @Test
    void chatDeniedWithoutPriorContact() {
        fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        msg("Chat hanya tersedia dengan pengguna yang mempublikasikan barang atau yang sudah menghubungimu.",
                () -> fx.chat.send(fx.owner.id(), fx.borrower.id(), "x"));
    }

    @Test
    void chatRulesAndMessages() {
        fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        assertTrue(fx.chat.canChat(fx.borrower.id(), fx.owner.id()));
        assertFalse(fx.chat.canChat(fx.owner.id(), fx.borrower.id()));
        assertTrue(fx.chat.canChat(fx.owner.id(), fx.adminUser.id()));
        assertTrue(fx.chat.canChat(fx.adminUser.id(), fx.other.id()));
        Item mine = fx.item(fx.other, "Z", ShareMethod.DIPINJAMKAN);
        fx.loan(mine, fx.owner, LoanStatus.SELESAI, 0, 1);
        fx.items.save(mine.markDeleted(fx.other.id(), "x", java.time.LocalDateTime.now(fx.clock)));
        assertTrue(fx.chat.canChat(fx.owner.id(), fx.other.id())); // lawan transaksi walau barang dihapus

        assertEquals("Halo", fx.chat.send(fx.borrower.id(), fx.owner.id(), " Halo ").text());
        msg("Pesan tidak boleh kosong.", () -> fx.chat.send(fx.borrower.id(), fx.owner.id(), " "));
        msg("Pesan tidak boleh kosong.", () -> fx.chat.send(fx.borrower.id(), fx.owner.id(), null));
        msg("Tidak bisa mengirim pesan ke diri sendiri.", () -> fx.chat.send(fx.owner.id(), fx.owner.id(), "x"));
        // percakapan dua arah: setelah mahasiswa menulis, publisher otomatis boleh membalas
        assertTrue(fx.chat.canChat(fx.owner.id(), fx.borrower.id()));
        assertEquals("Silakan", fx.chat.send(fx.owner.id(), fx.borrower.id(), "Silakan").text());
        thrown(EntityNotFoundException.class, () -> fx.chat.send(fx.owner.id(), 999, "x"));

        assertEquals(1, fx.chat.unreadTotal(fx.owner.id()));
        var convs = fx.chat.conversations(fx.owner.id());
        assertEquals(1, convs.size());
        assertEquals(1, convs.get(0).unread());
        assertEquals(fx.borrower.id(), convs.get(0).other().id());
        fx.clock.advance(Duration.ofMinutes(1));
        fx.chat.send(fx.owner.id(), fx.adminUser.id(), "Halo admin");
        assertEquals(fx.adminUser.id(), fx.chat.conversations(fx.owner.id()).get(0).other().id());
        assertEquals(0, fx.chat.conversations(fx.owner.id()).get(0).unread());

        var thread = fx.chat.thread(fx.owner.id(), fx.borrower.id());
        assertEquals(2, thread.size());
        assertEquals(0, fx.chat.unreadTotal(fx.owner.id()));
        assertEquals(2, fx.chat.thread(fx.owner.id(), fx.borrower.id()).size());
        assertEquals(0, fx.chat.thread(fx.owner.id(), fx.other.id()).size() + 0);
        thrown(AccessDeniedException.class, () -> fx.chat.thread(fx.borrower.id(), fx.other.id()));
        thrown(EntityNotFoundException.class, () -> fx.chat.thread(fx.owner.id(), 999));

        var img = fx.chat.sendAttachment(fx.borrower.id(), fx.owner.id(), true, fx.png("a.png"), " ");
        assertEquals(MessageKind.IMAGE, img.kind());
        assertNull(img.text());
        var doc = fx.chat.sendAttachment(fx.borrower.id(), fx.owner.id(), false, new Upload("a.pdf", new byte[] {1}), "Catatan");
        assertEquals(MessageKind.FILE, doc.kind());
        assertEquals("Catatan", doc.text());
        assertEquals("a.pdf", doc.attachmentName());
        msg("Format dokumen tidak didukung (PDF, Word, Excel, PowerPoint, TXT).",
                () -> fx.chat.sendAttachment(fx.borrower.id(), fx.owner.id(), false, fx.png("a.exe"), null));
        msg("Format foto harus JPG, PNG, WebP, atau GIF.",
                () -> fx.chat.sendAttachment(fx.borrower.id(), fx.owner.id(), true, fx.png("a.pdf"), null));
    }

    // ---------- laporan ----------
    private ReportCommand rc(ReportType t, String item, LocalDate date, List<Upload> photos, boolean ok) {
        return new ReportCommand(t, item, "Kronologi", date, "Lab", photos, ok);
    }

    @Test
    void reportSubmitAndValidation() {
        Report r = fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, " Kamera ", today, List.of(fx.png("a.png")), true));
        assertEquals(ReportStatus.DITERIMA, r.status());
        assertEquals("Kamera", r.itemName());
        assertEquals(NotificationAction.REPORT, fx.notes(fx.borrower).get(0).action());
        msg("Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.", () -> fx.report.submit(fx.borrower.id(), rc(null, "K", today, List.of(fx.png("a.png")), true)));
        msg("Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "", today, List.of(fx.png("a.png")), true)));
        msg("Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "K", null, List.of(fx.png("a.png")), true)));
        msg("Unggah minimal 1 foto bukti.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "K", today, List.of(), true)));
        msg("Unggah minimal 1 foto bukti.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "K", today, null, true)));
        msg("Centang pernyataan bahwa informasi ini benar.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "K", today, List.of(fx.png("a.png")), false)));
        msg("Tanggal kejadian tidak boleh di masa depan.", () -> fx.report.submit(fx.borrower.id(), rc(ReportType.HILANG, "K", today.plusDays(1), List.of(fx.png("a.png")), true)));
        assertEquals(1, fx.report.mine(fx.borrower.id()).size());
        assertEquals(r.id(), fx.report.get(fx.borrower.id(), r.id()).id());
        assertEquals(r.id(), fx.report.get(fx.adminUser.id(), r.id()).id());
        thrown(AccessDeniedException.class, () -> fx.report.get(fx.other.id(), r.id()));
        thrown(EntityNotFoundException.class, () -> fx.report.get(fx.other.id(), 999));
    }

    @Test
    void reportItemNamesAndAdminHandling() {
        fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
        fx.item(fx.other, "Kalkulator", ShareMethod.DIPINJAMKAN);
        Item gone = fx.item(fx.other, "Hilang", ShareMethod.DIPINJAMKAN);
        fx.moderation.removeByOwner(fx.other.id(), gone.id());
        assertEquals(List.of("Kalkulator", ReportUseCase.PERSONAL_ITEM), fx.report.itemNames());

        Report r = fx.report.submit(fx.borrower.id(), rc(ReportType.HILANG, "Kalkulator", today, List.of(fx.png("a.png")), true));
        thrown(AccessDeniedException.class, () -> fx.report.listAll(fx.owner.id()));
        assertEquals(1, fx.report.listAll(fx.adminUser.id()).size());
        fx.report.submit(fx.owner.id(), rc(ReportType.RUSAK, "Mouse", today, List.of(fx.png("a.png")), true));
        assertTrue(fx.report.listAll(fx.adminUser.id()).get(0).id() > r.id());
        assertEquals(ReportStatus.DITINJAU, fx.report.startReview(fx.adminUser.id(), r.id()).status());
        msg("Laporan ini sudah ditinjau.", () -> fx.report.startReview(fx.adminUser.id(), r.id()));
        msg("Isi hasil dan tindak lanjut.", () -> fx.report.resolve(fx.adminUser.id(), r.id(), " "));
        Report done = fx.report.resolve(fx.adminUser.id(), r.id(), " Sudah ditemukan ");
        assertEquals(ReportStatus.SELESAI, done.status());
        assertEquals("Sudah ditemukan", done.resolution());
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("Catatan: Sudah ditemukan"));
        assertEquals("✅", fx.notes(fx.borrower).get(0).icon());
        msg("Laporan ini sudah selesai.", () -> fx.report.resolve(fx.adminUser.id(), r.id(), "x"));
        thrown(EntityNotFoundException.class, () -> fx.report.startReview(fx.adminUser.id(), 999));
        thrown(AccessDeniedException.class, () -> fx.report.startReview(fx.owner.id(), r.id()));
        Report review = fx.report.submit(fx.other.id(), rc(ReportType.RUSAK, "Q", today, List.of(fx.png("a.png")), true));
        fx.report.startReview(fx.adminUser.id(), review.id());
        assertEquals("📝", fx.notes(fx.other).get(0).icon());
        assertFalse(fx.notes(fx.other).get(0).text().contains("Catatan"));
    }

    @Test
    void reportAdviceUsesConditionPhotos() {
        Item i = fx.item(fx.owner, "Kamera", ShareMethod.DIPINJAMKAN);
        Loan l = fx.loan(i, fx.borrower, LoanStatus.SELESAI, 0, 1);
        Report none = fx.report.submit(fx.borrower.id(), rc(ReportType.HILANG, "Kamera", today, List.of(fx.png("a.png")), true));
        var a0 = fx.report.advice(fx.borrower.id(), none.id());
        assertTrue(a0.before().isEmpty());
        assertTrue(a0.steps().get(0).startsWith("Periksa kembali"));
        List<Upload> two = List.of(fx.png("a.png"), fx.png("b.png"));
        fx.condition.save(fx.owner.id(), l.id(), CheckPhase.OUT, ConditionLevel.BAIK, "", two);
        fx.condition.save(fx.borrower.id(), l.id(), CheckPhase.IN, ConditionLevel.RUSAK, "", two);
        Report rusak = fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "Kamera", today, List.of(fx.png("a.png")), true));
        var a = fx.report.advice(fx.borrower.id(), rusak.id());
        assertTrue(a.before().isPresent());
        assertTrue(a.after().isPresent());
        assertTrue(a.steps().get(0).startsWith("Kumpulkan bukti"));
        Report other = fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "Tidak ada", today, List.of(fx.png("a.png")), true));
        assertTrue(fx.report.advice(fx.borrower.id(), other.id()).after().isEmpty());
    }

    // ---------- AI search ----------
    private AiSearchCommand ai(String prodi, List<String> courses, String story) {
        return new AiSearchCommand(prodi, "2025", courses, story, "Minggu ini");
    }

    @Test
    void aiSearchMatchesStockAndSortsByFit() {
        Item generic = fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
        Item prodiMatch = fx.items.save(fx.item(fx.other, "Kalkulator Scientific", ShareMethod.DIPINJAMKAN)
                .withDetails("Kalkulator Scientific", Category.ELEKTRONIK, ShareMethod.DIPINJAMKAN, 4, 7, "d", null,
                        List.of("S1 Informatika"), java.time.LocalDateTime.now(fx.clock)));
        fx.items.save(fx.item(fx.owner, "Mouse Lain", ShareMethod.DIPINJAMKAN).withDetails("Mouse Lain", Category.ELEKTRONIK,
                ShareMethod.DIPINJAMKAN, 4, 7, "d", null, List.of("S1 Teknik Elektro"), java.time.LocalDateTime.now(fx.clock)));
        fx.ratings.save(new Rating(null, generic.id(), 1, fx.borrower.id(), 5, java.time.LocalDateTime.now(fx.clock)));
        var res = fx.aiSearch().search(null, ai("S1 Informatika", List.of("AOK", "Kalkulus"), "butuh payung dan kabel"));
        assertEquals("Kalkulator Scientific", res.get(0).suggestedName());
        assertTrue(res.get(0).reason().endsWith("cocok untuk prodimu"));
        assertTrue(res.get(0).available());
        assertTrue(res.stream().anyMatch(r -> r.reason().endsWith("ditujukan untuk prodi lain")));
        var missing = res.stream().filter(r -> !r.available()).toList();
        assertTrue(missing.stream().anyMatch(r -> r.suggestedName().equals("Buku kalkulus")));
        assertTrue(missing.stream().anyMatch(r -> r.suggestedName().equals("Kabel hdmi")));
        assertFalse(res.get(res.size() - 1).available());
        assertEquals(0, missing.get(0).fit());
    }

    @Test
    void aiSearchDedupesValidatesAndSaves() {
        fx.ai = q -> List.of(new NeedSuggestion("Mouse", "a"), new NeedSuggestion("mouse", "b"));
        AiSearchUseCase uc = fx.aiSearch();
        var res = uc.search(null, ai("S1", List.of("X"), null));
        assertEquals(1, res.size());
        msg("Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.", () -> uc.search(null, ai("", List.of("X"), "")));
        msg("Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.", () -> uc.search(null, ai("S1", List.of(), "")));
        msg("Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.", () -> uc.search(null, ai("S1", null, "")));
        AiSearchRecord saved = uc.save(fx.owner.id(), ai("S1", List.of("X", "Y"), null), res);
        assertEquals("X, Y", saved.courses());
        assertEquals("", saved.story());
        assertEquals("Mouse", saved.suggestions());
        uc.save(fx.owner.id(), ai("S1", List.of("X"), "cerita"), res);
        assertEquals(2, uc.history(fx.owner.id()).size());
        assertEquals("cerita", uc.history(fx.owner.id()).get(0).story());
        assertEquals(0, uc.history(fx.other.id()).size());
    }

    // ---------- admin ----------
    @Test
    void adminFeatures() {
        Item i = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        Item j = fx.item(fx.owner, "B", ShareMethod.DIPINJAMKAN);
        fx.moderation.removeByOwner(fx.owner.id(), j.id());
        fx.loan(i, fx.borrower, LoanStatus.DISETUJUI, 0, 1);
        fx.loan(i, fx.other, LoanStatus.SEDANG_DIPINJAM, 0, 1);
        fx.loan(i, fx.other, LoanStatus.SELESAI, 0, 1);
        fx.loan(i, fx.other, LoanStatus.DITOLAK, 0, 1);
        fx.report.submit(fx.owner.id(), rc(ReportType.RUSAK, "A", today, List.of(fx.png("a.png")), true));
        var d = fx.admin.dashboard(fx.adminUser.id());
        assertEquals(3, d.users());
        assertEquals(1, d.activeItems());
        assertEquals(1, d.deletedItems());
        assertEquals(2, d.activeLoans());
        assertEquals(1, d.finishedLoans());
        assertEquals(1, d.openReports());
        assertEquals(1, d.totalReports());
        thrown(AccessDeniedException.class, () -> fx.admin.dashboard(fx.owner.id()));
        thrown(EntityNotFoundException.class, () -> fx.admin.dashboard(999));
        assertEquals(3, fx.admin.students(fx.adminUser.id()).size());
        assertTrue(fx.admin.setBlocked(fx.adminUser.id(), fx.owner.id(), true).blocked());
        assertFalse(fx.admin.setBlocked(fx.adminUser.id(), fx.owner.id(), false).blocked());
        msg("Akun admin tidak dapat dinonaktifkan.", () -> fx.admin.setBlocked(fx.adminUser.id(), fx.adminUser.id(), true));
        fx.admin.resetPassword(fx.adminUser.id(), fx.owner.id(), "passwordBaru1");
        assertEquals("h:passwordBaru1", fx.users.findById(fx.owner.id()).orElseThrow().passwordHash());
        msg("Password baru minimal 8 karakter.", () -> fx.admin.resetPassword(fx.adminUser.id(), fx.owner.id(), "x"));
        assertEquals(4, fx.admin.movements(fx.adminUser.id(), fx.other.id()).size() + 1);
        assertTrue(fx.admin.movements(fx.adminUser.id(), fx.owner.id()).get(0).id() > fx.admin.movements(fx.adminUser.id(), fx.owner.id()).get(3).id());
        thrown(EntityNotFoundException.class, () -> fx.admin.movements(fx.adminUser.id(), 999));
    }

    // ---------- presence ----------
    @Test
    void presence() {
        fx.clock.advance(Duration.ofMinutes(10));
        fx.presence.touch(fx.borrower.id());
        fx.presence.touch(999);
        var online = fx.presence.online(fx.owner.id());
        assertEquals(fx.owner.id(), online.get(0).id());
        assertEquals(2, online.size());
        assertEquals(fx.borrower.id(), online.get(1).id());
        User noSeen = fx.users.save(fx.other.withLastSeenAt(null));
        assertEquals(2, fx.presence.online(fx.owner.id()).size());
        assertEquals(noSeen.id(), fx.other.id());
    }

    // ---------- seed ----------
    @Test
    void seedAdminAndDemo() {
        Fx f = new Fx();
        assertTrue(f.seed.seedAdmin("root", "secret-root", "Root", "root@del.ac.id"));
        assertFalse(f.seed.seedAdmin("ROOT", "secret-root", "Root", "root@del.ac.id"));
        Fx g = new Fx();
        g.items.findAll().forEach(x -> g.items.deleteById(x.id()));
        assertTrue(g.seed.seedDemo("demo-password"));
        assertFalse(g.seed.seedDemo("demo-password"));
        assertEquals(12, g.items.findAll().size());
        assertEquals(4 + 5, g.users.findAll().size());
        assertEquals(4, g.loans.findAll().size());
        assertTrue(g.items.findAll().stream().anyMatch(it -> it.imagePath() != null));
        assertTrue(g.items.findAll().stream().anyMatch(it -> it.imagePath() == null));
        assertTrue(g.users.findByLogin("robin").orElseThrow().photoPath() == null);
        assertTrue(g.users.findAll().stream().anyMatch(u -> u.photoPath() != null && u.photoPath().endsWith("zoro.jpg")));
    }

    @Test
    void edgeCasesAcrossUseCases() {
        // chat: pesan sendiri, diterima-belum-dibaca, diterima-sudah-dibaca dalam satu percakapan
        fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        fx.item(fx.borrower, "B", ShareMethod.DIPINJAMKAN);
        fx.chat.send(fx.borrower.id(), fx.owner.id(), "satu");
        fx.chat.send(fx.owner.id(), fx.borrower.id(), "dua");
        fx.chat.thread(fx.owner.id(), fx.borrower.id());
        fx.chat.send(fx.borrower.id(), fx.owner.id(), "tiga");
        assertEquals(1, fx.chat.conversations(fx.owner.id()).get(0).unread());
        assertEquals(3, fx.chat.thread(fx.owner.id(), fx.borrower.id()).size());
        // laporan: pengguna tidak dikenal
        Report r = fx.report.submit(fx.borrower.id(), rc(ReportType.RUSAK, "K", today, List.of(fx.png("a.png")), true));
        thrown(EntityNotFoundException.class, () -> fx.report.get(999, r.id()));
        msg("Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.", () -> fx.report.submit(fx.borrower.id(),
                new ReportCommand(ReportType.RUSAK, "K", " ", today, "Lab", List.of(fx.png("a.png")), true)));
        msg("Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.", () -> fx.report.submit(fx.borrower.id(),
                new ReportCommand(ReportType.RUSAK, "K", "x", today, "", List.of(fx.png("a.png")), true)));
        // admin: laporan selesai tidak dihitung terbuka
        fx.report.resolve(fx.adminUser.id(), r.id(), "beres");
        assertEquals(0, fx.admin.dashboard(fx.adminUser.id()).openReports());
        assertEquals(1, fx.admin.dashboard(fx.adminUser.id()).totalReports());
    }

    @Test
    void aiSearchEdgeCases() {
        Item hidden = fx.item(fx.owner, "Mouse", ShareMethod.DIPINJAMKAN);
        fx.moderation.removeByOwner(fx.owner.id(), hidden.id());
        Item a = fx.item(fx.owner, "Mouse Biasa", ShareMethod.DIPINJAMKAN);
        Item b = fx.item(fx.other, "Mouse Gaming", ShareMethod.DIPINJAMKAN);
        fx.ratings.save(new Rating(null, b.id(), 1, fx.borrower.id(), 5, java.time.LocalDateTime.now(fx.clock)));
        fx.ai = q -> List.of(new NeedSuggestion("mouse", "perlu"), new NeedSuggestion("mouse bluetooth wireless", "nirkabel"));
        var res = fx.aiSearch().search(null, ai("S1 Informatika", List.of("X"), null));
        assertEquals("Mouse Gaming", res.get(0).suggestedName());
        assertEquals(2, res.size());
        assertFalse(res.get(1).available());
        assertNotEquals(a.id(), res.get(0).item().id());
        fx.items.save(fx.item(fx.owner, "Mouse", ShareMethod.DIPINJAMKAN));
        fx.ai = q -> List.of(new NeedSuggestion("mouse bluetooth wireless", "nirkabel"));
        var sub = fx.aiSearch().search(null, ai("S1 Informatika", List.of("X"), null));
        assertEquals("Mouse", sub.get(0).item().name().substring(0, 5));
    }

    @Test
    void profileInfoRequiresEmail() {
        msg("Nama, NIM, dan email wajib diisi.", () -> fx.profile.updateInfo(fx.owner.id(),
                new ProfileUseCase.InfoCommand("A", "1", "p", "a", " ", "w")));
        msg("Nama, NIM, dan email wajib diisi.", () -> fx.profile.updateInfo(fx.owner.id(),
                new ProfileUseCase.InfoCommand("A", null, "p", "a", "x@y.z", "w")));
    }
}
