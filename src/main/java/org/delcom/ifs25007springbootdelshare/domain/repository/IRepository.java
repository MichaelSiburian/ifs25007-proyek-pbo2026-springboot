package org.delcom.ifs25007springbootdelshare.domain.repository;

import java.util.List;
import java.util.Optional;

/** Kontrak dasar semua repository. */
public interface IRepository<T, ID> {

    /** Menyimpan entitas baru (id null) atau memperbarui yang sudah ada; mengembalikan hasil tersimpan. */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
