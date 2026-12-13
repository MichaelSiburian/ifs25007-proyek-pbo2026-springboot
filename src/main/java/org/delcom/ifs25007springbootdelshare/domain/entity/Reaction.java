package org.delcom.ifs25007springbootdelshare.domain.entity;

/** Suka atau favorit seorang pengguna pada sebuah barang. */
public record Reaction(Integer id, Integer userId, Integer itemId, ReactionKind kind) {

    public Reaction withId(Integer newId) {
        return new Reaction(newId, userId, itemId, kind);
    }
}
