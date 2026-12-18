package com.example.realestate.controller;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    //로그인 화면 요청
    @GetMapping("/login")
    public String login() {
        return "member/login";
    }

    //회원가입 폼 호출
    @GetMapping("/signup")
    public String signUpForm(Model model) {
        model.addAttribute("memberDto", new MemberDto());

        return "member/signUp";
    }

    //회원가입
    @PostMapping("/signup")
    public String signUp(@Valid @ModelAttribute("memberDto") MemberDto memberDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "member/signUp";
        }

        memberService.createMember(memberDto);

        return "redirect:/member/login";

    }
}
