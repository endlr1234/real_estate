package com.example.realestate.dto;

import com.example.realestate.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class NotificationDto {

    private Long id;
    private boolean advertised;
    private LocalDate advertisedDate;
    private String message;

    public static NotificationDto from(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.isAdvertised(),
                notification.getAdvertisedDate(),
                notification.getMessage()
        );
    }
}
