package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.blank;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage;
import org.delcom.ifs25007springbootdelshare.domain.entity.MessageKind;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.repository.IChatRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chat antar pengguna. */
public class ChatUseCase {

    /** Satu percakapan pada daftar chat. */
    public record Conversation(User other, ChatMessage last, int unread) {}

    private final IChatRepository chats;
    private final IUserRepository users;
    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IFileStorage storage;
    private final Clock clock;

    public ChatUseCase(IChatRepository chats, IUserRepository users, IItemRepository items, ILoanRepository loans,
            IFileStorage storage, Clock clock) {
        this.chats = chats;
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.storage = storage;
        this.clock = clock;
    }

    /**
     * Aturan: chat boleh dengan admin, pemilik barang aktif, atau lawan transaksi. Percakapan bersifat dua arah:
     * begitu salah satu pihak sudah mengirim pesan, pihak lainnya (mis. publisher yang menerima pesan dari
     * mahasiswa) otomatis boleh membalas.
     */
    public boolean canChat(Integer userId, Integer otherId) {
        User me = user(userId);
        User other = user(otherId);
        return me.isAdmin() || other.isAdmin() || items.findByOwnerId(otherId).stream().anyMatch(i -> !i.deleted())
                || loans.findByUserId(userId).stream().anyMatch(l -> l.involves(otherId))
                || !chats.findBetween(userId, otherId).isEmpty();
    }

    public List<Conversation> conversations(Integer userId) {
        Map<Integer, List<ChatMessage>> byOther = new LinkedHashMap<>();
        for (ChatMessage m : chats.findInvolving(userId)) {
            Integer other = m.senderId().equals(userId) ? m.receiverId() : m.senderId();
            byOther.computeIfAbsent(other, k -> new java.util.ArrayList<>()).add(m);
        }
        return byOther.entrySet().stream()
                .map(e -> new Conversation(user(e.getKey()), e.getValue().get(e.getValue().size() - 1),
                        (int) e.getValue().stream().filter(m -> m.receiverId().equals(userId) && !m.read()).count()))
                .sorted(Comparator.comparing((Conversation c) -> c.last().sentAt()).reversed())
                .toList();
    }

    /** Membuka percakapan: pesan masuk ditandai dibaca. */
    public List<ChatMessage> thread(Integer userId, Integer otherId) {
        user(otherId);
        List<ChatMessage> messages = chats.findBetween(userId, otherId);
        if (messages.isEmpty() && !canChat(userId, otherId)) {
            throw new AccessDeniedException("Chat hanya tersedia dengan pengguna yang mempublikasikan barang atau yang sudah menghubungimu.");
        }
        return messages.stream().map(m -> m.receiverId().equals(userId) && !m.read() ? chats.save(m.asRead()) : m)
                .toList();
    }

    public ChatMessage send(Integer userId, Integer otherId, String text) {
        required(!blank(text), "Pesan tidak boleh kosong.");
        return post(userId, otherId, MessageKind.TEXT, text.trim(), null, null);
    }

    public ChatMessage sendAttachment(Integer userId, Integer otherId, boolean image, Upload upload,
            String caption) {
        String path = image ? ImageUploads.saveImage(storage, upload) : ImageUploads.saveDocument(storage, upload);
        return post(userId, otherId, image ? MessageKind.IMAGE : MessageKind.FILE,
                blank(caption) ? null : caption.trim(), path, upload.name());
    }

    public long unreadTotal(Integer userId) {
        return chats.findInvolving(userId).stream().filter(m -> m.receiverId().equals(userId) && !m.read()).count();
    }

    private ChatMessage post(Integer userId, Integer otherId, MessageKind kind, String text, String path,
            String name) {
        user(otherId);
        required(!userId.equals(otherId), "Tidak bisa mengirim pesan ke diri sendiri.");
        if (!canChat(userId, otherId)) {
            throw new AccessDeniedException("Chat hanya tersedia dengan pengguna yang mempublikasikan barang atau yang sudah menghubungimu.");
        }
        return chats.save(new ChatMessage(null, userId, otherId, kind, text, path, name, LocalDateTime.now(clock),
                false));
    }

    private User user(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }
}
