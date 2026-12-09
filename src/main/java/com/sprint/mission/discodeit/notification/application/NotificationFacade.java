package com.sprint.mission.discodeit.notification.application;

import com.sprint.mission.discodeit.notification.application.service.NotificationService;
import com.sprint.mission.discodeit.notification.web.dto.NotificationDto;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationFacade {

    private final NotificationService notificationService;

    public List<NotificationDto> findAllByReceiverId(UUID receiverId) {
        return notificationService.findAllByReceiverId(receiverId);
    }

    public void delete(UUID notificationId) {
        notificationService.delete(notificationId);
    }
}
