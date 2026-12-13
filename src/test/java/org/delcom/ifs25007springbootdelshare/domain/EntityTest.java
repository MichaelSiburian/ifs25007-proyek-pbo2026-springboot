package org.delcom.ifs25007springbootdelshare.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class EntityTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 10, 0);

    @Test
    void enumLabelsAndHelpers() {
        assertEquals("Elektronik", Category.ELEKTRONIK.label());
        assertEquals("🔌", Category.ELEKTRONIK.emoji());
        assertEquals("Mahasiswa", Role.USER.label());
        assertEquals("Dipinjamkan", ShareMethod.DIPINJAMKAN.label());
        assertEquals("Menunggu", ItemStatus.MENUNGGU.label());
        assertEquals("Lecet ringan", ConditionLevel.LECET_RINGAN.label());
        assertEquals("Saat diambil", CheckPhase.OUT.label());
        assertEquals("Hilang", ReportType.HILANG.label());
        assertEquals("Ditinjau", ReportStatus.DITINJAU.label());
        assertEquals("Foto", MessageKind.IMAGE.label());
        assertEquals("Chat", NotificationAction.CHAT.label());
        assertEquals("Suka", ReactionKind.LIKE.label());
        assertEquals("ke-%d kali", ContributionTag.KE_N_KALI.label());
        for (LoanStatus s : LoanStatus.values()) {
            assertEquals(s.ordinal() <= LoanStatus.SEDANG_DIPINJAM.ordinal(), s.isActive());
            assertNotNull(s.label());
        }
    }

    @Test
    void userHelpers() {
        User u = new User(1, "m", "Michael Siburian", "Full", "1", "p", "a", "w", "e", "h", Role.ADMIN, null, false, NOW, NOW);
        assertTrue(u.isAdmin());
        assertEquals("Michael", u.firstName());
        assertEquals("Solo", u.withId(2).withProfile("f", "n", "p", "a", "e", "w").withPasswordHash("x")
                .withPhotoPath("p").withBlocked(true).withLastSeenAt(NOW).role() == Role.ADMIN ? "Solo" : "x");
        assertEquals("Luffy", new User(2, "l", "Luffy", "L", "1", "p", "a", "w", "e", "h", Role.USER, null, false, NOW, NOW).firstName());
        assertFalse(new User(2, "l", "Luffy", "L", "1", "p", "a", "w", "e", "h", Role.USER, null, false, NOW, NOW).isAdmin());
    }

    @Test
    void itemHelpers() {
        Item i = new Item(1, 2, "n", Category.LAINNYA, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 4, 7, "d", "e", null,
                List.of(), false, null, null, null, NOW, NOW);
        assertTrue(i.isGift());
        assertEquals(9, i.withId(9).id());
        assertEquals(ItemStatus.MENUNGGU, i.withStatus(ItemStatus.MENUNGGU, NOW).status());
        Item changed = i.withDetails("baru", Category.AKADEMIK, ShareMethod.DIPINJAMKAN, 3, 5, "dd", "/x", List.of("p"), NOW);
        assertEquals("📚", changed.emoji());
        assertFalse(changed.isGift());
        assertTrue(i.markDeleted(1, "r", NOW).deleted());
        assertFalse(i.markDeleted(1, "r", NOW).restored(NOW).deleted());
    }

    @Test
    void otherRecordsWithId() {
        assertEquals(5, new Rating(null, 1, 1, 1, 5, NOW).withId(5).id());
        assertEquals(5, new Reaction(null, 1, 1, ReactionKind.LIKE).withId(5).id());
        assertEquals(5, new ConditionCheck(null, 1, CheckPhase.IN, ConditionLevel.BAIK, "", List.of(), NOW).withId(5).id());
        assertEquals(5, new UserNotification(null, 1, "t", "x", "i", NOW.toLocalDate(), NOW.toLocalTime(), true, NotificationAction.NONE, null).withId(5).id());
        assertEquals(5, new ChatMessage(null, 1, 2, MessageKind.TEXT, "t", null, null, NOW, false).withId(5).id());
        assertEquals(5, new Report(null, 1, ReportType.RUSAK, "i", "c", NOW.toLocalDate(), "l", List.of(), ReportStatus.DITERIMA, null, NOW).withId(5).id());
        assertEquals(5, new ContributionLog(null, 1, 2, null, "i", null, "b", NOW.toLocalDate(), 0, ContributionTag.DIBERIKAN, 1).withId(5).id());
        assertEquals(5, new AiSearchRecord(null, 1, "p", "a", "c", "s", "w", "x", NOW).withId(5).id());
        Loan l = new Loan(null, 1, 2, 3, NOW.toLocalDate(), LoanStatus.DISETUJUI, null, null, null, null, null, false, null, false, false, false, NOW);
        assertEquals(5, l.withId(5).id());
        assertTrue(l.involves(2));
        assertTrue(l.involves(3));
        assertFalse(l.involves(4));
    }

    @Test
    void exceptionHierarchy() {
        assertInstanceOf(DomainException.class, new ValidationException("a"));
        assertInstanceOf(DomainException.class, new EntityNotFoundException("a"));
        assertInstanceOf(DomainException.class, new AccessDeniedException("a"));
        Throwable cause = new RuntimeException("c");
        assertSame(cause, new DomainException("m", cause).getCause());
    }
}
