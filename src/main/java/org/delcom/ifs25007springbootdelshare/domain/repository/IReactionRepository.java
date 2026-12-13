package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Reaction;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReactionKind;
import java.util.List;
import java.util.Optional;

public interface IReactionRepository extends IRepository<Reaction, Integer> {

    Optional<Reaction> findByUserItemKind(Integer userId, Integer itemId, ReactionKind kind);

    List<Reaction> findByItemAndKind(Integer itemId, ReactionKind kind);
}
