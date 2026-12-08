package com.sprint.mission.discodeit.global.common;

import org.slf4j.event.Level;

public interface ErrorCode {

  Level getLevel();

  int getStatus();

  String getMessage();

  String name();
}
