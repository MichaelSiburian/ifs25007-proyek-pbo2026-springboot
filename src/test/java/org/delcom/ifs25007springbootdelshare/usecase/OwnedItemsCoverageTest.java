package org.delcom.ifs25007springbootdelshare.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class OwnedItemsCoverageTest {

    private final Fx fx = new Fx();

    private Item item(String name) {
        return fx.item(fx.owner, name, ShareMethod.DIPINJAMKAN);
    }

    @Test
    void ownedItemsAreOrderedByUrgencyThenNewest() {
        Item idleOld = item("idle-lama");
        Item approved = item("disetujui");
        Item pendingOld = item("menunggu-lama");
        Item lent = item("dipinjam");
        Item pendingNew = item("menunggu-baru");
        Item idleNew = item("idle-baru");
        Item gone = item("dihapus");
        fx.items.save(gone.markDeleted(fx.owner.id(), "x", LocalDateTime.now(fx.clock)));

        fx.loan(approved, fx.borrower, LoanStatus.DISETUJUI, 0, 1);
        fx.loan(pendingOld, fx.borrower, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        fx.loan(lent, fx.borrower, LoanStatus.SEDANG_DIPINJAM, 0, 1);
        fx.loan(pendingNew, fx.borrower, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        fx.loan(pendingNew, fx.other, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        fx.loan(idleOld, fx.borrower, LoanStatus.SELESAI, 0, 1); // selesai tanpa catatan poin

        var owned = fx.loanUc.ownedItems(fx.owner.id(), null);

        assertEquals(List.of("menunggu-baru", "menunggu-lama", "dipinjam", "disetujui", "idle-baru", "idle-lama"),
                owned.stream().map(o -> o.item().name()).toList());
        assertEquals(2, owned.get(0).pending());
        assertEquals(1, owned.get(5).completed());
        assertEquals(0, owned.get(5).points());

        Category mine = idleNew.category();
        for (Category c : Category.values()) {
            assertEquals(c == mine ? 6 : 0, fx.loanUc.ownedItems(fx.owner.id(), c).size());
        }
    }
}
