package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.msg;
import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.thrown;
import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase.*;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class ItemModerationTest {

    private final Fx fx = new Fx();

    private ItemCommand cmd(String name, ShareMethod method, Integer maxDays, Upload image) {
        return new ItemCommand(name, Category.ELEKTRONIK, method, 4.5, maxDays, "Deskripsi", List.of("S1 Informatika"),
                true, image);
    }

    @Test
    void createLendingItem() {
        Item i = fx.itemUc.create(fx.owner.id(), cmd(" Mouse ", ShareMethod.DIPINJAMKAN, 99, fx.png("m.png")));
        assertEquals("Mouse", i.name());
        assertEquals(ItemUseCase.LIMIT_MAX_DAYS, i.maxDays());
        assertEquals(ItemStatus.TERSEDIA, i.status());
        assertTrue(i.imagePath().startsWith("/uploads/"));
        assertEquals("🔌", i.emoji());
        assertEquals(1, fx.notes(fx.owner).size());
        assertTrue(i.isGift() == false);
    }

    @Test
    void createVariants() {
        assertEquals(7, fx.itemUc.create(fx.owner.id(), cmd("Buku", ShareMethod.DIBERIKAN, 20, null)).maxDays());
        Item lend = fx.itemUc.create(fx.owner.id(), cmd("Kabel", ShareMethod.DIPINJAMKAN, null, null));
        assertEquals(7, lend.maxDays());
        assertNull(lend.imagePath());
        assertEquals(1, fx.itemUc.create(fx.owner.id(), cmd("Kabel2", ShareMethod.DIPINJAMKAN, 0, null)).maxDays());
        Item noProdi = fx.itemUc.create(fx.owner.id(), new ItemCommand("X", Category.LAINNYA, ShareMethod.DIPINJAMKAN,
                5, 3, "d", null, true, null));
        assertTrue(noProdi.recommendedProdi().isEmpty());
    }

    @Test
    void createValidations() {
        msg("Nama produk, kategori, dan deskripsi wajib diisi.",
                () -> fx.itemUc.create(fx.owner.id(), cmd("", ShareMethod.DIPINJAMKAN, 3, null)));
        msg("Nama produk, kategori, dan deskripsi wajib diisi.", () -> fx.itemUc.create(fx.owner.id(),
                new ItemCommand("A", null, ShareMethod.DIPINJAMKAN, 4, 3, "d", null, true, null)));
        msg("Pilih metode berbagi.", () -> fx.itemUc.create(fx.owner.id(),
                new ItemCommand("A", Category.LAINNYA, null, 4, 3, "d", null, true, null)));
        msg("Kamu harus menyetujui ketentuan panduan.", () -> fx.itemUc.create(fx.owner.id(),
                new ItemCommand("A", Category.LAINNYA, ShareMethod.DIBERIKAN, 4, 3, "d", null, false, null)));
        msg("Kondisi fisik harus antara 1 dan 5.", () -> fx.itemUc.create(fx.owner.id(),
                new ItemCommand("A", Category.LAINNYA, ShareMethod.DIBERIKAN, 6, 3, "d", null, true, null)));
        msg("Kondisi fisik harus antara 1 dan 5.", () -> fx.itemUc.create(fx.owner.id(),
                new ItemCommand("A", Category.LAINNYA, ShareMethod.DIBERIKAN, 0, 3, "d", null, true, null)));
    }

    @Test
    void updateByOwner() {
        Item i = fx.itemUc.create(fx.owner.id(), cmd("Mouse", ShareMethod.DIPINJAMKAN, 5, fx.png("a.png")));
        Item same = fx.itemUc.update(fx.owner.id(), i.id(), cmd("Mouse Baru", ShareMethod.DIPINJAMKAN, 5, null));
        assertEquals("Mouse Baru", same.name());
        assertEquals(i.imagePath(), same.imagePath());
        Item changed = fx.itemUc.update(fx.owner.id(), i.id(), cmd("Mouse", ShareMethod.DIBERIKAN, 5, fx.png("b.png")));
        assertNotEquals(i.imagePath(), changed.imagePath());
        assertEquals(1, fx.storage.deleted.size());
        Item noOld = fx.item(fx.owner, "Polos", ShareMethod.DIPINJAMKAN);
        fx.itemUc.update(fx.owner.id(), noOld.id(), cmd("Polos", ShareMethod.DIPINJAMKAN, 5, fx.png("c.png")));
        assertEquals(1, fx.storage.deleted.size());
        thrown(AccessDeniedException.class, () -> fx.itemUc.update(fx.other.id(), i.id(), cmd("x", ShareMethod.DIBERIKAN, 1, null)));
        thrown(EntityNotFoundException.class, () -> fx.itemUc.update(fx.owner.id(), 999, cmd("x", ShareMethod.DIBERIKAN, 1, null)));
        fx.moderation.removeByOwner(fx.owner.id(), i.id());
        msg("Barang ini sudah dihapus.", () -> fx.itemUc.update(fx.owner.id(), i.id(), cmd("x", ShareMethod.DIBERIKAN, 1, null)));
    }

    @Test
    void detailAndVisibility() {
        Item i = fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
        var d = fx.itemUc.detail(fx.borrower.id(), i.id());
        assertEquals("#DEL-1532001-99EX", d.code());
        assertFalse(d.liked());
        assertFalse(d.favorite());
        assertTrue(d.card().fresh());
        assertEquals("Belum ada rating", d.card().ratingText());
        thrown(EntityNotFoundException.class, () -> fx.itemUc.detail(fx.borrower.id(), 999));
        thrown(EntityNotFoundException.class, () -> fx.itemUc.detail(999, i.id()));
        fx.moderation.removeByOwner(fx.owner.id(), i.id());
        thrown(EntityNotFoundException.class, () -> fx.itemUc.detail(fx.borrower.id(), i.id()));
        assertTrue(fx.itemUc.detail(fx.adminUser.id(), i.id()).card().item().deleted());
        fx.clock.advance(Duration.ofDays(3));
        Item old = fx.item(fx.owner, "Lama", ShareMethod.DIPINJAMKAN);
        fx.clock.advance(Duration.ofDays(2));
        assertFalse(fx.itemUc.card(old).fresh());
        Item noDate = new Item(null, fx.owner.id(), "N", Category.LAINNYA, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 4,
                7, "d", "e", null, List.of(), false, null, null, null, null, null);
        assertFalse(fx.itemUc.card(fx.items.save(noDate)).fresh());
    }

    @Test
    void searchFiltersAndSorts() {
        Item a = fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
        Item b = fx.itemUc.create(fx.borrower.id(), new ItemCommand("buku Kalkulus", Category.AKADEMIK,
                ShareMethod.DIBERIKAN, 4, 7, "Bagus", null, true, null));
        Item c = fx.item(fx.other, "Mouse", ShareMethod.DIPINJAMKAN);
        fx.items.save(c.withStatus(ItemStatus.DIPINJAMKAN, java.time.LocalDateTime.now(fx.clock)));
        Item gone = fx.item(fx.other, "Hilang", ShareMethod.DIPINJAMKAN);
        fx.moderation.removeByOwner(fx.other.id(), gone.id());
        fx.ratings.save(new Rating(null, a.id(), 1, fx.borrower.id(), 5, java.time.LocalDateTime.now(fx.clock)));
        fx.ratings.save(new Rating(null, b.id(), 2, fx.owner.id(), 3, java.time.LocalDateTime.now(fx.clock)));

        assertEquals(3, fx.itemUc.search(ItemFilter.all()).size());
        assertEquals(2, fx.itemUc.search(new ItemFilter(" kalkul ", null, null, null, null, null)).size());
        assertEquals(1, fx.itemUc.search(new ItemFilter(null, Category.AKADEMIK, null, null, null, SortBy.TERBARU)).size());
        assertEquals(1, fx.itemUc.search(new ItemFilter(null, null, ItemStatus.DIPINJAMKAN, null, null, null)).size());
        assertEquals(1, fx.itemUc.search(new ItemFilter(null, null, null, ShareMethod.DIBERIKAN, null, null)).size());
        assertEquals(1, fx.itemUc.search(new ItemFilter(null, null, null, null, fx.owner.id(), null)).size());
        assertEquals("Kalkulator", fx.itemUc.search(new ItemFilter(null, null, null, null, null, SortBy.RATING)).get(0).item().name());
        assertEquals("buku Kalkulus", fx.itemUc.search(new ItemFilter(null, null, null, null, null, SortBy.NAMA)).get(0).item().name());
        assertEquals("Mouse", fx.itemUc.search(new ItemFilter(null, null, null, null, null, SortBy.TERBARU)).get(0).item().name());
        assertEquals("5.0/5 (1)", fx.itemUc.card(a).ratingText());
    }

    @Test
    void suggestionsExcludeGivenAndDeleted() {
        Item a = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        Item given = fx.item(fx.owner, "B", ShareMethod.DIBERIKAN);
        fx.items.save(given.withStatus(ItemStatus.DIBERIKAN, java.time.LocalDateTime.now(fx.clock)));
        Item c = fx.item(fx.owner, "C", ShareMethod.DIPINJAMKAN);
        fx.moderation.removeByOwner(fx.owner.id(), c.id());
        fx.item(fx.owner, "D", ShareMethod.DIPINJAMKAN);
        var s = fx.itemUc.suggestions(9);
        assertEquals(2, s.size());
        assertEquals("D", s.get(0).item().name());
        assertEquals(1, fx.itemUc.suggestions(1).size());
        assertEquals(a.id(), s.get(1).item().id());
    }

    @Test
    void toggleAvailability() {
        Item i = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        assertEquals(ItemStatus.DIPINJAMKAN, fx.itemUc.toggleAvailability(fx.owner.id(), i.id()).status());
        assertEquals(ItemStatus.TERSEDIA, fx.itemUc.toggleAvailability(fx.owner.id(), i.id()).status());
        thrown(AccessDeniedException.class, () -> fx.itemUc.toggleAvailability(fx.other.id(), i.id()));
        Item g = fx.item(fx.owner, "G", ShareMethod.DIBERIKAN);
        fx.items.save(g.withStatus(ItemStatus.DIBERIKAN, java.time.LocalDateTime.now(fx.clock)));
        msg("Barang sudah diberikan, status tidak dapat diubah.", () -> fx.itemUc.toggleAvailability(fx.owner.id(), g.id()));
    }

    @Test
    void likesAndFavorites() {
        Item i = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        assertTrue(fx.itemUc.toggleLike(fx.borrower.id(), i.id()));
        assertEquals(1, fx.itemUc.card(i).likes());
        assertTrue(fx.itemUc.detail(fx.borrower.id(), i.id()).liked());
        assertFalse(fx.itemUc.toggleLike(fx.borrower.id(), i.id()));
        msg("Kamu tidak bisa menyukai barang milikmu sendiri.", () -> fx.itemUc.toggleLike(fx.owner.id(), i.id()));
        assertTrue(fx.itemUc.toggleFavorite(fx.borrower.id(), i.id()));
        assertTrue(fx.itemUc.detail(fx.borrower.id(), i.id()).favorite());
        assertFalse(fx.itemUc.toggleFavorite(fx.borrower.id(), i.id()));
        thrown(EntityNotFoundException.class, () -> fx.itemUc.toggleFavorite(fx.borrower.id(), 99));
    }

    @Test
    void ownerDeleteSuspendsActiveLoansAndAdminRestores() {
        Item i = fx.item(fx.owner, "Kamera", ShareMethod.DIPINJAMKAN);
        Loan pending = fx.loan(i, fx.borrower, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        Loan done = fx.loan(i, fx.other, LoanStatus.SELESAI, 0, 1);
        fx.moderation.removeByOwner(fx.owner.id(), i.id());
        assertTrue(fx.items.findById(i.id()).orElseThrow().deleted());
        assertEquals(ModerationUseCase.OWNER_REASON, fx.items.findById(i.id()).orElseThrow().deleteReason());
        Loan p = fx.loans.findById(pending.id()).orElseThrow();
        assertEquals(LoanStatus.DIBATALKAN, p.status());
        assertEquals(LoanStatus.MENUNGGU_PERSETUJUAN, p.suspendedFrom());
        assertEquals(LoanStatus.SELESAI, fx.loans.findById(done.id()).orElseThrow().status());
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("dihapus pemiliknya"));
        fx.moderation.removeByOwner(fx.owner.id(), i.id()); // sudah dihapus: tidak berubah
        assertEquals(1, fx.moderation.listItems(true).size());
        thrown(AccessDeniedException.class, () -> fx.moderation.removeByOwner(fx.other.id(), i.id()));

        fx.moderation.restore(fx.adminUser.id(), i.id());
        assertFalse(fx.items.findById(i.id()).orElseThrow().deleted());
        assertEquals(LoanStatus.MENUNGGU_PERSETUJUAN, fx.loans.findById(pending.id()).orElseThrow().status());
        assertNull(fx.loans.findById(pending.id()).orElseThrow().suspendedFrom());
        assertEquals("Transaksi dipulihkan", fx.notes(fx.borrower).get(0).title());
        assertEquals("Barang dipulihkan", fx.notes(fx.owner).get(0).title());
        msg("Barang ini tidak sedang dihapus.", () -> fx.moderation.restore(fx.adminUser.id(), i.id()));
        thrown(AccessDeniedException.class, () -> fx.moderation.restore(fx.owner.id(), i.id()));
    }

    @Test
    void adminRemoveNotifiesAndChatsOwner() {
        Item i = fx.item(fx.owner, "Kamera", ShareMethod.DIPINJAMKAN);
        fx.loan(i, fx.borrower, LoanStatus.SEDANG_DIPINJAM, 0, 1);
        msg("Alasan wajib diisi.", () -> fx.moderation.removeByAdmin(fx.adminUser.id(), i.id(), " "));
        thrown(AccessDeniedException.class, () -> fx.moderation.removeByAdmin(fx.owner.id(), i.id(), "x"));
        thrown(EntityNotFoundException.class, () -> fx.moderation.removeByAdmin(fx.adminUser.id(), 99, "x"));
        thrown(EntityNotFoundException.class, () -> fx.moderation.removeByAdmin(99, i.id(), "x"));
        fx.moderation.removeByAdmin(fx.adminUser.id(), i.id(), " Melanggar aturan ");
        assertEquals("Barang ditangguhkan admin", fx.notes(fx.owner).get(0).title());
        assertEquals(NotificationAction.CHAT, fx.notes(fx.owner).get(0).action());
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("ditangguhkan admin"));
        var msgs = fx.chats.findBetween(fx.adminUser.id(), fx.owner.id());
        assertEquals(1, msgs.size());
        assertTrue(msgs.get(0).text().contains("Melanggar aturan"));
        assertEquals(1, fx.moderation.listItems(true).size());
        assertEquals(0, fx.moderation.listItems(false).size());
        fx.moderation.contactOwner(fx.adminUser.id(), fx.owner.id());
        thrown(EntityNotFoundException.class, () -> fx.moderation.contactOwner(fx.adminUser.id(), 999));
        thrown(AccessDeniedException.class, () -> fx.moderation.contactOwner(fx.owner.id(), fx.owner.id()));
    }

    @Test
    void cardFailsWhenOwnerMissing() {
        Item i = fx.item(fx.other, "Z", ShareMethod.DIPINJAMKAN);
        fx.users.deleteById(fx.other.id());
        thrown(EntityNotFoundException.class, () -> fx.itemUc.card(i));
    }
}
