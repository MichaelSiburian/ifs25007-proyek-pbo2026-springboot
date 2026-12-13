package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import java.util.List;

public interface IItemRepository extends IRepository<Item, Integer> {

    List<Item> findByOwnerId(Integer ownerId);
}
