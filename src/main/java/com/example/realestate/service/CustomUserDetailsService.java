package com.example.realestate.service;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberStatus;
import com.example.realestate.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {

            Member member = memberRepository.findByLoginId(loginId).orElseThrow(() ->
                            new UsernameNotFoundException("회원을 찾을 수 없습니다."));

            return User.withUsername(member.getLoginId())
                    .password(member.getPassword())
                    .roles(member.getMemberRole().name())
                    .disabled(member.getMemberStatus() != MemberStatus.APPROVED)
                    .build();
    }
}
