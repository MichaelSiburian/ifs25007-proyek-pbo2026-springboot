package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.blank;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.MessageKind;
import org.delcom.ifs25007springbootdelshare.domain.entity.NotificationAction;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.repository.IChatRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Penghapusan barang yang bisa dipulihkan (soft delete) oleh pemilik atau admin. */
public class ModerationUseCase {

    public static final String OWNER_REASON = "Dihapus oleh pemilik";

    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IUserRepository users;
    private final IChatRepository chats;
    private final Notifier notifier;
    private final Clock clock;

    public ModerationUseCase(IItemRepository items, ILoanRepository loans, IUserRepository users,
            IChatRepository chats, Notifier notifier, Clock clock) {
        this.items = items;
        this.loans = loans;
        this.users = users;
        this.chats = chats;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Pemilik menghapus barangnya sendiri. */
    public void removeByOwner(Integer ownerId, Integer itemId) {
        Item item = find(itemId);
        if (!item.ownerId().equals(ownerId)) {
            throw new AccessDeniedException("Hanya pemilik atau admin yang dapat menghapus barang ini.");
        }
        remove(item, ownerId, OWNER_REASON, false);
    }

    /** Admin menangguhkan barang: pemilik diberi tahu lewat notifikasi dan chat. */
    public void removeByAdmin(Integer adminId, Integer itemId, String reason) {
        requireAdmin(adminId);
        required(!blank(reason), "Alasan wajib diisi.");
        remove(find(itemId), adminId, reason.trim(), true);
    }

    public void restore(Integer adminId, Integer itemId) {
        requireAdmin(adminId);
        Item item = find(itemId);
        required(item.deleted(), "Barang ini tidak sedang dihapus.");
        items.save(item.restored(LocalDateTime.now(clock)));
        for (Loan l : loans.findByItemId(itemId)) {
            if (l.suspendedFrom() != null) {
                loans.save(l.withSuspended(l.suspendedFrom(), null));
                notifier.notify(l.borrowerId(), "Transaksi dipulihkan",
                        item.name() + " tersedia kembali, status permintaanmu dikembalikan.", "♻️");
            }
        }
        notifier.notify(item.ownerId(), "Barang dipulihkan",
                item.name() + " kembali tampil di DelShare dengan status sebelumnya.", "♻️");
    }

    /** Admin membuka percakapan dengan pemilik barang. */
    public void contactOwner(Integer adminId, Integer ownerId) {
        requireAdmin(adminId);
        users.findById(ownerId).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    public List<Item> listItems(boolean deleted) {
        return items.findAll().stream().filter(i -> i.deleted() == deleted).toList();
    }

    private void remove(Item item, Integer by, String reason, boolean byAdmin) {
        if (item.deleted()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        items.save(item.markDeleted(by, reason, now));
        for (Loan l : loans.findByItemId(item.id())) {
            if (l.status().isActive()) {
                loans.save(l.withSuspended(LoanStatus.DIBATALKAN, l.status()));
                notifier.notify(l.borrowerId(), "Transaksi dibatalkan", item.name()
                        + (byAdmin ? " ditangguhkan admin" : " dihapus pemiliknya")
                        + ", permintaanmu otomatis dibatalkan.", "🚫");
            }
        }
        if (byAdmin) {
            notifier.notify(item.ownerId(), "Barang ditangguhkan admin",
                    item.name() + " ditangguhkan. Alasan: " + reason, "🚫", NotificationAction.CHAT, by);
            chats.save(new ChatMessage(null, by, item.ownerId(), MessageKind.TEXT,
                    "Barang \"" + item.name() + "\" ditangguhkan. Alasan: " + reason, null, null, now, false));
        }
    }

    private Item find(Integer itemId) {
        return items.findById(itemId).orElseThrow(() -> new EntityNotFoundException("Barang tidak tersedia."));
    }

    private void requireAdmin(Integer userId) {
        User u = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
        if (!u.isAdmin()) {
            throw new AccessDeniedException("Hanya admin yang dapat melakukan aksi ini.");
        }
    }
}
