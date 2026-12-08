package com.sprint.mission.discodeit.channel.domain;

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
public enum ChannelErrorCode implements ErrorCode {
  CHANNEL_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "채널을 찾을 수 없습니다."
  ),
  PRIVATE_CHANNEL_UPDATE(
      Level.WARN,
      HttpURLConnection.HTTP_BAD_REQUEST,
      "업데이트할 수 없는 채널입니다."
  ),
  READ_STATUS_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "읽음 상태를 찾을 수 없습니다."
  );

  Level level;
  int status;
  String message;
}
