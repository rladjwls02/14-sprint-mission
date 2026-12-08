package com.sprint.mission.discodeit.user.api;

public record UserAuthInfo(
    UserInfo userDto,
    String password
) {
}
