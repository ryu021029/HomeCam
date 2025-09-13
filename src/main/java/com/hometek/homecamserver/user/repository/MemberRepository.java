package com.hometek.homecamserver.user.repository;

import com.hometek.homecamserver.user.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Member findByUserId(String userId);
    boolean existsByUserId(String userId);


    void deleteByUserId(String userId);


}
