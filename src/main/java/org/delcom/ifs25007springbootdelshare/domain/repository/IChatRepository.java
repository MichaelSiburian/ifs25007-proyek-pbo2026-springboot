package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage;
import java.util.List;

public interface IChatRepository extends IRepository<ChatMessage, Integer> {

    /** Pesan dua arah antara dua pengguna, urut dari yang terlama. */
    List<ChatMessage> findBetween(Integer userA, Integer userB);

    /** Semua pesan yang dikirim atau diterima pengguna. */
    List<ChatMessage> findInvolving(Integer userId);
}
