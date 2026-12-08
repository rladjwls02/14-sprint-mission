package com.sprint.mission.discodeit.binarycontent.domain;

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
public enum BinaryContentErrorCode implements ErrorCode {
  ERROR_FILES_STORE(
      Level.WARN,
      HttpURLConnection.HTTP_SERVER_ERROR,
      "파일 입출력 도중 문제가 발생했습니다."
  );

  Level level;
  int status;
  String message;
}
