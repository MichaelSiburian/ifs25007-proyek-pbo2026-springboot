package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;

public class InMemoryChatRepository extends InMemoryRepository<ChatMessage> implements IChatRepository {

    public InMemoryChatRepository() {
        super(ChatMessage::id, ChatMessage::withId);
    }

    @Override
    public List<ChatMessage> findBetween(Integer userA, Integer userB) {
        return where(m -> (m.senderId().equals(userA) && m.receiverId().equals(userB))
                || (m.senderId().equals(userB) && m.receiverId().equals(userA)));
    }

    @Override
    public List<ChatMessage> findInvolving(Integer userId) {
        return where(m -> m.senderId().equals(userId) || m.receiverId().equals(userId));
    }
}
