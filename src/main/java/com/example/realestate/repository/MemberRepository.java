package com.example.realestate.repository;

import com.example.realestate.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Member save(Member member);

    Optional<Member> findById(Long id);

    Optional<Member> findByLoginId(String loginId);

    boolean existsByLoginId(String loginId);

    Page<Member> findAll(Pageable pageable);

    void deleteById(Long id);
}
