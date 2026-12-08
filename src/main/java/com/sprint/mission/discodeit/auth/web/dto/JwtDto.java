package com.sprint.mission.discodeit.auth.web.dto;

import com.sprint.mission.discodeit.user.api.UserInfo;

public record JwtDto(
    UserInfo userDto,
    String accessToken
) {}
