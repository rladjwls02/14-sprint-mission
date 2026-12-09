package com.sprint.mission.discodeit.notification.domain;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import java.net.HttpURLConnection;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.event.Level;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public enum NotificationErrorCode implements ErrorCode {
  NOTIFICATION_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "알림을 찾을 수 없습니다."
  );

  Level level;
  int status;
  String message;
}
