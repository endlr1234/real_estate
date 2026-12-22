package com.example.realestate.controller;

import com.example.realestate.dto.NotificationDto;
import com.example.realestate.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/noti")
public class NotificationController {

    private final NotificationService notificationService;

    //오늘 알림 요청
    @GetMapping("/today")
    @ResponseBody
    public List<NotificationDto> getTodayNotifications(@AuthenticationPrincipal UserDetails userDetails) {
        return notificationService.findTodayNotifications(userDetails.getUsername());
    }

    //알림 완료된 목록 확인
    @GetMapping("/completed")
    public String getCompletedNotifications(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        List<NotificationDto> notificationDtos = notificationService.findAdvertised(userDetails.getUsername());

        model.addAttribute("notifications", notificationDtos);

        return "notification/completed";
    }

    //알림 삭제
    @PostMapping("/{notificationId}/delete")
    public String deleteNotification(@PathVariable("notificationId") Long notificationId, @AuthenticationPrincipal UserDetails userDetails) {
        notificationService.deleteById(notificationId, userDetails.getUsername());

        return "redirect:/noti/completed";
    }
}
