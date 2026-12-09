package com.sprint.mission.discodeit.notification.web;


import com.sprint.mission.discodeit.notification.application.NotificationFacade;
import com.sprint.mission.discodeit.notification.web.dto.NotificationDto;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationFacade notificationFacade;

    @GetMapping
    public ResponseEntity<List<NotificationDto>> readAll(
        @AuthenticationPrincipal(expression = "userDto.id()") UUID receiverId) {
        List<NotificationDto> results = notificationFacade.findAllByReceiverId(receiverId);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(results);
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Void> delete(@PathVariable("notificationId") UUID notificationId) {
        notificationFacade.delete(notificationId);
        return ResponseEntity
            .noContent()
            .build();
    }

}
