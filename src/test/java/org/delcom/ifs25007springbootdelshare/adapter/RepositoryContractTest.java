package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import java.time.*;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Uji kontrak: perilaku repository di memori dan JDBC harus identik. */
class RepositoryContractTest {

    static Stream<Arguments> repos() {
        return Stream.of(Arguments.of("memory", (Supplier<Repos>) Repos::memory),
                Arguments.of("jdbc", (Supplier<Repos>) Repos::jdbc));
    }

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 10, 30, 15);
    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);

    private User user(Repos r, String name) {
        return r.users().save(new User(null, name, "Nama " + name, "Full " + name, "11S2500" + name.length(), "S1",
                "2025", "0812", name + "@del.ac.id", "hash", Role.USER, null, false, NOW, NOW));
    }

    private Item item(Repos r, User owner, String name) {
        return r.items().save(new Item(null, owner.id(), name, Category.AKADEMIK, ItemStatus.TERSEDIA,
                ShareMethod.DIPINJAMKAN, 4.5, 7, "desk", "📚", "/uploads/a.png", List.of("S1 A", "S1 B"), false, null,
                null, null, NOW, NOW));
    }

    private Loan loan(Repos r, Item i, User borrower) {
        return r.loans().save(new Loan(null, i.id(), borrower.id(), i.ownerId(), DAY, LoanStatus.SEDANG_DIPINJAM, DAY,
                DAY.plusDays(2), LocalTime.of(9, 5), null, null, false, null, false, true, false, NOW));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("repos")
    void usersContract(String name, Supplier<Repos> factory) {
        Repos r = factory.get();
        User a = user(r, "alpha");
        assertNotNull(a.id());
        User back = r.users().findById(a.id()).orElseThrow();
        assertEquals(a, back);
        assertTrue(r.users().findById(999).isEmpty());
        User b = user(r, "beta");
        assertEquals(2, r.users().findAll().size());
        assertEquals(a.id(), r.users().findByLogin("ALPHA").orElseThrow().id());
        assertEquals(b.id(), r.users().findByLogin("BETA@del.ac.id").orElseThrow().id());
        assertEquals(a.id(), r.users().findByLogin(a.nim()).orElseThrow().id());
        assertTrue(r.users().findByLogin("none").isEmpty());
        assertTrue(r.users().existsByUsername("Alpha"));
        assertFalse(r.users().existsByUsername("zzz"));
        assertTrue(r.users().existsByEmail("alpha@DEL.ac.id"));
        assertFalse(r.users().existsByEmail("zzz"));
        assertTrue(r.users().existsByNim(a.nim()));
        assertFalse(r.users().existsByNim("zzz"));
        User updated = r.users().save(a.withBlocked(true).withPhotoPath("/uploads/x.png").withLastSeenAt(null));
        assertTrue(r.users().findById(a.id()).orElseThrow().blocked());
        assertNull(r.users().findById(a.id()).orElseThrow().lastSeenAt());
        assertEquals(updated, r.users().findById(a.id()).orElseThrow());
        assertThrows(EntityNotFoundException.class, () -> r.users().save(a.withId(999)));
        r.users().deleteById(b.id());
        assertEquals(1, r.users().findAll().size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("repos")
    void itemsAndLoansContract(String name, Supplier<Repos> factory) {
        Repos r = factory.get();
        User owner = user(r, "owner");
        User borrower = user(r, "borrower");
        Item i = item(r, owner, "Kalkulator");
        assertEquals(i, r.items().findById(i.id()).orElseThrow());
        assertEquals(List.of("S1 A", "S1 B"), r.items().findById(i.id()).orElseThrow().recommendedProdi());
        Item noProdi = r.items().save(item(r, owner, "Polos").withDetails("Polos", Category.LAINNYA,
                ShareMethod.DIBERIKAN, 3, 7, "d", null, List.of(), NOW));
        assertTrue(r.items().findById(noProdi.id()).orElseThrow().recommendedProdi().isEmpty());
        assertEquals(2, r.items().findByOwnerId(owner.id()).size());
        assertEquals(0, r.items().findByOwnerId(borrower.id()).size());
        Item gone = r.items().save(i.markDeleted(owner.id(), "alasan", NOW));
        Item back = r.items().findById(i.id()).orElseThrow();
        assertEquals(gone, back);
        assertTrue(back.deleted());
        assertEquals(owner.id(), back.deletedBy());
        r.items().save(back.restored(NOW).withStatus(ItemStatus.MENUNGGU, NOW));
        assertNull(r.items().findById(i.id()).orElseThrow().deletedAt());

        Loan l = loan(r, i, borrower);
        assertEquals(l, r.loans().findById(l.id()).orElseThrow());
        assertEquals(1, r.loans().findByUserId(owner.id()).size());
        assertEquals(1, r.loans().findByUserId(borrower.id()).size());
        assertEquals(0, r.loans().findByUserId(999).size());
        assertEquals(1, r.loans().findByItemId(i.id()).size());
        Loan done = r.loans().save(l.withReturned(DAY, LocalTime.of(17, 0), true).withReminders(true, true, true)
                .withSuspended(LoanStatus.DIBATALKAN, LoanStatus.SEDANG_DIPINJAM).withPicked(LoanStatus.SELESAI,
                        LocalTime.NOON).withStatus(LoanStatus.SELESAI));
        assertEquals(done, r.loans().findById(l.id()).orElseThrow());
        assertEquals(1, r.loans().findAll().size());
        r.loans().deleteById(l.id());
        assertTrue(r.loans().findAll().isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("repos")
    void checksRatingsReactionsContract(String name, Supplier<Repos> factory) {
        Repos r = factory.get();
        User owner = user(r, "owner");
        User borrower = user(r, "borrower");
        Item i = item(r, owner, "K");
        Loan l = loan(r, i, borrower);
        ConditionCheck c = r.checks().save(new ConditionCheck(null, l.id(), CheckPhase.OUT, ConditionLevel.BAIK, "ok",
                List.of("/uploads/1.png", "/uploads/2.png"), NOW));
        assertEquals(c, r.checks().findById(c.id()).orElseThrow());
        assertEquals(1, r.checks().findByLoanId(l.id()).size());
        assertTrue(r.checks().findByLoanIdAndPhase(l.id(), CheckPhase.OUT).isPresent());
        assertTrue(r.checks().findByLoanIdAndPhase(l.id(), CheckPhase.IN).isEmpty());
        r.checks().save(new ConditionCheck(c.id(), l.id(), CheckPhase.OUT, ConditionLevel.RUSAK, "", List.of(), NOW));
        assertEquals(ConditionLevel.RUSAK, r.checks().findById(c.id()).orElseThrow().level());
        assertEquals(0, r.checks().findById(c.id()).orElseThrow().photos().size());

        Rating rt = r.ratings().save(new Rating(null, i.id(), l.id(), borrower.id(), 5, NOW));
        assertEquals(rt, r.ratings().findById(rt.id()).orElseThrow());
        assertEquals(1, r.ratings().findByItemId(i.id()).size());
        assertTrue(r.ratings().findByLoanId(l.id()).isPresent());
        assertTrue(r.ratings().findByLoanId(999).isEmpty());

        Reaction like = r.reactions().save(new Reaction(null, borrower.id(), i.id(), ReactionKind.LIKE));
        assertEquals(like, r.reactions().findById(like.id()).orElseThrow());
        assertTrue(r.reactions().findByUserItemKind(borrower.id(), i.id(), ReactionKind.LIKE).isPresent());
        assertTrue(r.reactions().findByUserItemKind(borrower.id(), i.id(), ReactionKind.FAVORITE).isEmpty());
        assertEquals(1, r.reactions().findByItemAndKind(i.id(), ReactionKind.LIKE).size());
        r.reactions().deleteById(like.id());
        assertEquals(0, r.reactions().findByItemAndKind(i.id(), ReactionKind.LIKE).size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("repos")
    void notificationsChatsReportsLogsAiContract(String name, Supplier<Repos> factory) {
        Repos r = factory.get();
        User a = user(r, "a1");
        User b = user(r, "b2");
        User c = user(r, "c3");

        UserNotification n1 = r.notifications().save(new UserNotification(null, a.id(), "T1", "x", "📦", DAY,
                LocalTime.of(8, 0, 1), true, NotificationAction.CHAT, 7));
        UserNotification n2 = r.notifications().save(new UserNotification(null, a.id(), "T2", "y", "📦", DAY,
                LocalTime.of(9, 0), true, NotificationAction.NONE, null));
        r.notifications().save(new UserNotification(null, b.id(), "T3", "z", "📦", DAY, LocalTime.of(9, 0), true,
                NotificationAction.ACTIVITY, null));
        assertEquals(n1, r.notifications().findById(n1.id()).orElseThrow());
        assertEquals(List.of(n2.id(), n1.id()), r.notifications().findByUserId(a.id()).stream().map(UserNotification::id).toList());
        r.notifications().save(n1.asRead());
        assertFalse(r.notifications().findById(n1.id()).orElseThrow().unread());

        ChatMessage m1 = r.chats().save(new ChatMessage(null, a.id(), b.id(), MessageKind.TEXT, "hi", null, null, NOW, false));
        ChatMessage m2 = r.chats().save(new ChatMessage(null, b.id(), a.id(), MessageKind.IMAGE, null, "/uploads/i.png", "i.png", NOW, false));
        r.chats().save(new ChatMessage(null, a.id(), c.id(), MessageKind.FILE, "f", "/uploads/f.pdf", "f.pdf", NOW, true));
        assertEquals(m1, r.chats().findById(m1.id()).orElseThrow());
        assertEquals(List.of(m1.id(), m2.id()), r.chats().findBetween(a.id(), b.id()).stream().map(ChatMessage::id).toList());
        assertEquals(2, r.chats().findBetween(b.id(), a.id()).size());
        assertEquals(3, r.chats().findInvolving(a.id()).size());
        assertEquals(2, r.chats().findInvolving(b.id()).size());
        r.chats().save(m1.asRead());
        assertTrue(r.chats().findById(m1.id()).orElseThrow().read());

        Report rp1 = r.reports().save(new Report(null, a.id(), ReportType.RUSAK, "K", "kron", DAY, "Lab",
                List.of("/uploads/p.png"), ReportStatus.DITERIMA, null, NOW));
        Report rp2 = r.reports().save(new Report(null, a.id(), ReportType.HILANG, "K2", "kron", DAY, "Lab", List.of(),
                ReportStatus.DITERIMA, null, NOW));
        assertEquals(rp1, r.reports().findById(rp1.id()).orElseThrow());
        assertEquals(List.of(rp2.id(), rp1.id()), r.reports().findByUserId(a.id()).stream().map(Report::id).toList());
        r.reports().save(rp1.withStatus(ReportStatus.SELESAI, "beres"));
        assertEquals("beres", r.reports().findById(rp1.id()).orElseThrow().resolution());

        ContributionLog g1 = r.logs().save(new ContributionLog(null, a.id(), b.id(), null, "K", null, "B", DAY, 10,
                ContributionTag.PENGGUNA_BARU, 1));
        ContributionLog g2 = r.logs().save(new ContributionLog(null, a.id(), c.id(), 5, "K", "/i.png", "C", DAY, 0,
                ContributionTag.KE_N_KALI, 4));
        assertEquals(g1, r.logs().findById(g1.id()).orElseThrow());
        assertEquals(g2, r.logs().findById(g2.id()).orElseThrow());
        assertEquals(List.of(g2.id(), g1.id()), r.logs().findByOwnerId(a.id()).stream().map(ContributionLog::id).toList());

        AiSearchRecord s1 = r.ai().save(new AiSearchRecord(null, a.id(), "S1", "2025", "AOK, JARKOM", "cerita", "Minggu ini", "mouse", NOW));
        AiSearchRecord s2 = r.ai().save(new AiSearchRecord(null, a.id(), "S1", "2025", "AOK", "", "Hari ini", "", NOW));
        assertEquals(s1, r.ai().findById(s1.id()).orElseThrow());
        assertEquals(List.of(s2.id(), s1.id()), r.ai().findByUserId(a.id()).stream().map(AiSearchRecord::id).toList());
        assertEquals(0, r.ai().findByUserId(b.id()).size());
    }

    @Test
    void saveWithUnknownIdFailsOnEveryRepository() {
        for (Supplier<Repos> f : List.<Supplier<Repos>>of(Repos::memory, Repos::jdbc)) {
            Repos r = f.get();
            assertThrows(EntityNotFoundException.class, () -> r.items().save(
                    new Item(99, 1, "n", Category.LAINNYA, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 3, 7, "d", "e", null,
                            List.of(), false, null, null, null, NOW, NOW)));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("repos")
    void finderMismatchesAreExcluded(String name, Supplier<Repos> factory) {
        Repos r = factory.get();
        User u1 = user(r, "one");
        User u2 = user(r, "two");
        Item i1 = item(r, u1, "A");
        Item i2 = item(r, u1, "B");
        Loan l1 = loan(r, i1, u2);
        Loan l2 = loan(r, i2, u2);
        r.reactions().save(new Reaction(null, u1.id(), i1.id(), ReactionKind.LIKE));
        r.reactions().save(new Reaction(null, u2.id(), i1.id(), ReactionKind.LIKE));
        r.reactions().save(new Reaction(null, u2.id(), i2.id(), ReactionKind.LIKE));
        r.reactions().save(new Reaction(null, u2.id(), i1.id(), ReactionKind.FAVORITE));
        assertEquals(2, r.reactions().findByItemAndKind(i1.id(), ReactionKind.LIKE).size());
        assertEquals(1, r.reactions().findByItemAndKind(i1.id(), ReactionKind.FAVORITE).size());
        assertTrue(r.reactions().findByUserItemKind(u1.id(), i2.id(), ReactionKind.LIKE).isEmpty());
        assertTrue(r.reactions().findByUserItemKind(u2.id(), i1.id(), ReactionKind.LIKE).isPresent());
        assertTrue(r.reactions().findByUserItemKind(u1.id(), i1.id(), ReactionKind.FAVORITE).isEmpty());
        r.checks().save(new ConditionCheck(null, l1.id(), CheckPhase.IN, ConditionLevel.BAIK, "", List.of(), NOW));
        r.checks().save(new ConditionCheck(null, l2.id(), CheckPhase.OUT, ConditionLevel.BAIK, "", List.of(), NOW));
        assertTrue(r.checks().findByLoanIdAndPhase(l2.id(), CheckPhase.IN).isEmpty());
        assertTrue(r.checks().findByLoanIdAndPhase(l1.id(), CheckPhase.OUT).isEmpty());
        assertTrue(r.checks().findByLoanIdAndPhase(l1.id(), CheckPhase.IN).isPresent());
        r.ratings().save(new Rating(null, i1.id(), l1.id(), u2.id(), 4, NOW));
        assertEquals(0, r.ratings().findByItemId(i2.id()).size());
        assertTrue(r.ratings().findByLoanId(l2.id()).isEmpty());
        assertEquals(0, r.loans().findByItemId(999).size());
        assertEquals(1, r.chats().findBetween(u1.id(), u2.id()).size() + (r.chats().findInvolving(u1.id()).isEmpty() ? 1 : 0));
    }
}
