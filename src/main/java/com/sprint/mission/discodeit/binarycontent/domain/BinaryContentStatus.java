package com.sprint.mission.discodeit.binarycontent.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BinaryContentStatus {
  PROCESSING("진행중..."),
  SUCCESS("성공"),
  FAIL("실패");

  private final String description;
}
