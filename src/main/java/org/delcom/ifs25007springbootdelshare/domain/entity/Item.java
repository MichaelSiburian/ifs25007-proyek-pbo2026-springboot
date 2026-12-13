package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Barang yang dibagikan (dipinjamkan atau diberikan) oleh seorang pemilik. */
public record Item(
        Integer id,
        Integer ownerId,
        String name,
        Category category,
        ItemStatus status,
        ShareMethod method,
        double conditionScore,
        int maxDays,
        String description,
        String emoji,
        String imagePath,
        List<String> recommendedProdi,
        boolean deleted,
        Integer deletedBy,
        LocalDateTime deletedAt,
        String deleteReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public Item withId(Integer newId) {
        return new Item(newId, ownerId, name, category, status, method, conditionScore, maxDays, description, emoji,
                imagePath, recommendedProdi, deleted, deletedBy, deletedAt, deleteReason, createdAt, updatedAt);
    }

    public Item withStatus(ItemStatus newStatus, LocalDateTime now) {
        return new Item(id, ownerId, name, category, newStatus, method, conditionScore, maxDays, description, emoji,
                imagePath, recommendedProdi, deleted, deletedBy, deletedAt, deleteReason, createdAt, now);
    }

    public Item withDetails(String newName, Category newCategory, ShareMethod newMethod, double newCondition,
            int newMaxDays, String newDescription, String newImage, List<String> newProdi, LocalDateTime now) {
        return new Item(id, ownerId, newName, newCategory, status, newMethod, newCondition, newMaxDays,
                newDescription, newCategory.emoji(), newImage, newProdi, deleted, deletedBy, deletedAt, deleteReason,
                createdAt, now);
    }

    public Item markDeleted(Integer by, String reason, LocalDateTime now) {
        return new Item(id, ownerId, name, category, status, method, conditionScore, maxDays, description, emoji,
                imagePath, recommendedProdi, true, by, now, reason, createdAt, now);
    }

    public Item restored(LocalDateTime now) {
        return new Item(id, ownerId, name, category, status, method, conditionScore, maxDays, description, emoji,
                imagePath, recommendedProdi, false, null, null, null, createdAt, now);
    }

    public boolean isGift() {
        return method == ShareMethod.DIBERIKAN;
    }
}
