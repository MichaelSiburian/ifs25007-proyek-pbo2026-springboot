package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;
import java.util.Optional;

public class InMemoryReactionRepository extends InMemoryRepository<Reaction> implements IReactionRepository {

    public InMemoryReactionRepository() {
        super(Reaction::id, Reaction::withId);
    }

    @Override
    public Optional<Reaction> findByUserItemKind(Integer userId, Integer itemId, ReactionKind kind) {
        return firstWhere(r -> r.userId().equals(userId) && r.itemId().equals(itemId) && r.kind() == kind);
    }

    @Override
    public List<Reaction> findByItemAndKind(Integer itemId, ReactionKind kind) {
        return where(r -> r.itemId().equals(itemId) && r.kind() == kind);
    }
}
