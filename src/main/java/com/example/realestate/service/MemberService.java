package com.example.realestate.service;

import com.example.realestate.dto.AdminMemberDto;
import com.example.realestate.dto.MemberDto;
import com.example.realestate.entity.Member;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    //회원 저장
    @Transactional
    public Long createMember(MemberDto memberDto) {

        Member member = Member.builder()
                .loginId(memberDto.getLoginId())
                .password(passwordEncoder.encode(memberDto.getPassword()))
                .name(memberDto.getName())
                .email(memberDto.getEmail())
                .phone(memberDto.getPhone())
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.PENDING)
                .build();

        Member savedMember = memberRepository.save(member);

        log.info("회원 생성 완료 memberId = {}, loginId = {}", savedMember.getId(),  savedMember.getLoginId());

        return savedMember.getId();
    }

    //로그인 아이디로 찾기
    public Member findByLoginId(String loginId) {

        return memberRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResourceNotFoundException("회원을 찾을 수 없습니다."));
    }

    //회원이 존재하는지 확인
    public boolean existsByLoginId(String loginId) {
        return memberRepository.existsByLoginId(loginId);
    }

    //전체회원 조회
    public Page<AdminMemberDto> findAll(Pageable pageable) {
        return memberRepository.findAll(pageable).map(AdminMemberDto::from);
    }

    //회원id값으로 조회
    public Member findById(Long id) {
        return memberRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 회원입니다."));
    }

    //회원 승인 거절
    public void confirmMember(Long memberId, MemberStatus memberStatus) {
        Member member = memberRepository.findById(memberId).orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 회원입니다."));
        member.confirmMember(memberStatus);
    }

    //회원 수정
    @Transactional
    public void updateMember(MemberDto memberDto, String loginId) {
        Member member = memberRepository.findByLoginId(loginId).orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 회원입니다."));

        member.updateMember(
                memberDto.getPassword() == null || memberDto.getPassword().isEmpty()
                        ? null
                        : passwordEncoder.encode(memberDto.getPassword()),
                memberDto.getName(),
                memberDto.getEmail(),
                memberDto.getPhone()
        );

    }

    //회원 삭제
    @Transactional
    public void deleteMember(Long memberId) {
        memberRepository.deleteById(memberId);
    }

}
