package com.sprint.mission.discodeit.user.application.mapper;

import com.sprint.mission.discodeit.auth.api.UserSessionApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentQueryApi;
import com.sprint.mission.discodeit.user.api.UserInfo;
import com.sprint.mission.discodeit.user.domain.User;
import com.sprint.mission.discodeit.user.web.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

  private final UserSessionApi userSessionApi;
  private final BinaryContentQueryApi binaryContentQueryApi;

  public UserDto toDto(User user) {
    boolean online = userSessionApi.isOnline(user.getId());
    BinaryContentInfo profile = resolveProfile(user);
    return new UserDto(
        user.getId(),
        user.getCreatedAt(),
        user.getUpdatedAt(),
        user.getUsername(),
        user.getEmail(),
        user.getProfileId(),
        online,
        profile,
        user.getRole()
    );
  }

  public UserInfo toInfo(User user) {
    boolean online = userSessionApi.isOnline(user.getId());
    BinaryContentInfo profile = resolveProfile(user);
    return new UserInfo(
        user.getId(),
        user.getCreatedAt(),
        user.getUpdatedAt(),
        user.getUsername(),
        user.getEmail(),
        user.getProfileId(),
        online,
        profile,
        user.getRole()
    );
  }

  private BinaryContentInfo resolveProfile(User user) {
    return user.getProfileId() != null
        ? binaryContentQueryApi.findInfo(user.getProfileId()).orElse(null)
        : null;
  }
}
