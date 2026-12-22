package com.example.realestate.controller;

import com.example.realestate.dto.AdminMemberDto;
import com.example.realestate.entity.MemberStatus;
import com.example.realestate.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final MemberService memberService;

    //관리자 페이지
    @GetMapping
    public String home() {
        return "admin/index";
    }

    //전체 회원 조회
    @GetMapping("/member")
    public String member(@PageableDefault(size = 10)Pageable pageable, Model model) {
        model.addAttribute("members", memberService.findAll(pageable));
        return "admin/member";
    }

    //회원 승인
    @PostMapping("/member/{memberId}/approve")
    public String approveMember(@PathVariable("memberId") Long memberId) {
        memberService.confirmMember(memberId, MemberStatus.APPROVED);
        return "redirect:/admin/member";
    }

    //회원 거절
    @PostMapping("/member/{memberId}/reject")
    public String rejectMember(@PathVariable("memberId") Long memberId) {
        memberService.confirmMember(memberId, MemberStatus.REJECTED);
        return "redirect:/admin/member";
    }

    //삭제 폼 호출
    @GetMapping("/member/{memberId}/delete")
    public String deleteMemberForm(@PathVariable("memberId") Long memberId, Model model) {
        model.addAttribute("member", AdminMemberDto.from(memberService.findById(memberId)));
        return "admin/deleteMember";
    }

    //삭제
    @PostMapping("/member/{memberId}/delete")
    public String deleteMember(@PathVariable("memberId") Long memberId) {
        memberService.deleteMember(memberId);
        return "redirect:/admin/member";
    }
}
