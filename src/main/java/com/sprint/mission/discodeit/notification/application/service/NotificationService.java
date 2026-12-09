package com.sprint.mission.discodeit.notification.application.service;

import com.sprint.mission.discodeit.notification.web.dto.NotificationDto;
import java.util.List;
import java.util.UUID;

public interface NotificationService {

  List<NotificationDto> findAllByReceiverId(UUID receiverId);

  void delete(UUID notificationId);

  NotificationDto create(UUID receiverId, String title, String content);
}
