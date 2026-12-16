package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;
import java.util.Optional;

public class InMemoryItemRepository extends InMemoryRepository<Item> implements IItemRepository {

    public InMemoryItemRepository() {
        super(Item::id, Item::withId);
    }

    @Override
    public Optional<Item> lockById(Integer id) {
        return findById(id);
    }

    @Override
    public List<Item> findByOwnerId(Integer ownerId) {
        return where(i -> i.ownerId().equals(ownerId));
    }
}
