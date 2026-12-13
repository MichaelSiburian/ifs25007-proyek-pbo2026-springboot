package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;

/** Satu pesan dalam percakapan dua pengguna. */
public record ChatMessage(
        Integer id,
        Integer senderId,
        Integer receiverId,
        MessageKind kind,
        String text,
        String attachmentPath,
        String attachmentName,
        LocalDateTime sentAt,
        boolean read) {

    public ChatMessage withId(Integer newId) {
        return new ChatMessage(newId, senderId, receiverId, kind, text, attachmentPath, attachmentName, sentAt, read);
    }

    public ChatMessage asRead() {
        return new ChatMessage(id, senderId, receiverId, kind, text, attachmentPath, attachmentName, sentAt, true);
    }
}
