package com.sprint.mission.discodeit.global.common;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
    Instant instant,
    String code,
    String message,
    Map<String, Object> details,
    String exceptionType,
    int status
) {}
