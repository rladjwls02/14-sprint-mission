package com.sprint.mission.discodeit.user.application.service;

import com.sprint.mission.discodeit.auth.api.UserSessionApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCommandApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCreateCommand;
import com.sprint.mission.discodeit.user.api.UserAuthInfo;
import com.sprint.mission.discodeit.user.api.UserInfo;
import com.sprint.mission.discodeit.user.application.mapper.UserMapper;
import com.sprint.mission.discodeit.user.domain.Role;
import com.sprint.mission.discodeit.user.web.dto.UserCreateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserDto;
import com.sprint.mission.discodeit.user.web.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.user.domain.exception.EmailAlreadyExistsException;
import com.sprint.mission.discodeit.user.domain.exception.UserNotFoundException;
import com.sprint.mission.discodeit.user.domain.exception.UsernameAlreadyExistsException;
import com.sprint.mission.discodeit.user.domain.User;
import com.sprint.mission.discodeit.user.domain.UserStatus;
import com.sprint.mission.discodeit.user.domain.UserRepository;
import com.sprint.mission.discodeit.user.domain.UserStatusRepository;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class BasicUserService implements UserService {

  private final UserRepository userRepository;
  private final UserStatusRepository userStatusRepository;
  private final BinaryContentCommandApi binaryContentCommandApi;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final UserSessionApi userSessionApi;

  @Override
  @Transactional
  public UserDto create(UserCreateRequest userCreateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateRequest) {
    log.info("유저 생성 요청 - 입력 이름: {} 입력 이메일: {}", userCreateRequest.username(), userCreateRequest.email());
    String username = userCreateRequest.username();
    String email = userCreateRequest.email();

    if (userRepository.existsByEmail(email)) {
      throw new EmailAlreadyExistsException(email);
    }
    if (userRepository.existsByUsername(username)) {
      throw new UsernameAlreadyExistsException(username);
    }

    UUID profileId = optionalProfileCreateRequest
        .map(request -> binaryContentCommandApi.create(request).id())
        .orElse(null);
    String hashedPassword = passwordEncoder.encode(userCreateRequest.password());
    User createdUser = userRepository.save(
        new User(username, email, hashedPassword, profileId)
    );
    userStatusRepository.save(new UserStatus(createdUser.getId(), Instant.now()));
    return userMapper.toDto(createdUser);
  }

  @Override
  public boolean existsById(UUID userId) {
    return userRepository.existsById(userId);
  }

  @Override
  public void validateExists(UUID userId) {
    if (!userRepository.existsById(userId)) {
      throw new UserNotFoundException(userId);
    }
  }

  @Override
  public UserDto find(UUID userId) {
    return userRepository.findById(userId)
        .map(userMapper::toDto)
        .orElseThrow(() -> new UserNotFoundException(userId));
  }

  @Override
  public Optional<UserInfo> findInfo(UUID userId) {
    return userRepository.findById(userId)
        .map(userMapper::toInfo);
  }

  @Override
  public Optional<UserAuthInfo> findAuthByUsername(String username) {
    return userRepository.findByUsername(username)
        .map(user -> new UserAuthInfo(userMapper.toInfo(user), user.getPassword()));
  }

  @Override
  @Transactional
  public UserInfo updateRole(UUID userId, Role newRole) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));
    user.updateRole(newRole);
    return userMapper.toInfo(user);
  }

  @Override
  @Transactional
  public void initAdmin(String username, String email, String rawPassword) {
    if (userRepository.existsByUsername(username)) {
      return;
    }
    User admin = new User(username, email, passwordEncoder.encode(rawPassword), null);
    admin.updateRole(Role.ADMIN);
    userRepository.save(admin);
  }

  @Override
  public List<UserDto> findAll() {
    return userRepository.findAll()
        .stream()
        .map(userMapper::toDto)
        .toList();
  }

  @Override
  @PreAuthorize("principal.userDto.id() == #userId")
  @Transactional
  public UserDto update(UUID userId, UserUpdateRequest userUpdateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateRequest) {
    long requestedFieldCount = Stream.of(
            userUpdateRequest.newUsername(),
            userUpdateRequest.newEmail(),
            userUpdateRequest.newPassword()
        )
        .filter(Objects::nonNull)
        .count();
    log.info("유저 업데이트 요청 - userId={}, requestedFieldCount={}",
        userId, requestedFieldCount);

    User user = userRepository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));

    String newUsername = userUpdateRequest.newUsername();
    String newEmail = userUpdateRequest.newEmail();
    if (newEmail != null && !newEmail.equals(user.getEmail()) //널이 아니다 && 기존값과 같지 않으면서 && ...
        && userRepository.existsByEmail(newEmail)) {
      throw new EmailAlreadyExistsException(newEmail);
    }
    if (newUsername != null && !newUsername.equals(user.getUsername()) //널이 아니다 && 기존값과 같지 않으면서 && ...
        && userRepository.existsByUsername(newUsername)) {
      throw new UsernameAlreadyExistsException(newUsername);
    }

    UUID newProfileId = optionalProfileCreateRequest
        .map(request -> {
          if (user.getProfileId() != null) {
            binaryContentCommandApi.delete(user.getProfileId());
          }
          return binaryContentCommandApi.create(request).id();
        })
        .orElse(null);

    String hashedPassword = null;
    if (!Objects.isNull(userUpdateRequest.newPassword())) {
      hashedPassword = passwordEncoder.encode(userUpdateRequest.newPassword());
    }
    /* 트랜잭션 사용해서 컨텍스트내에서 기존값과 새로운값을 비교 <- dirty checking
     * 커밋시 dirty checking에서 값이 바뀌었따면 업데이트 쿼리 날림 <- .save() 생략가능 */
    user.update(newUsername, newEmail, hashedPassword, newProfileId);
    return userMapper.toDto(user); // <- 이거 실행되고 커밋, db에 업데이트 쿼리 날림 @Transactional 덕분
  }

  /* 안의 값이 boolean 판별되야함
   * true면 메서드 실행, false면 403 권한예외 발생 */
  @Override
  @PreAuthorize("principal.userDto.id() == #userId")
  @Transactional
  public void delete(UUID userId) {
    log.info("유저 삭제 요청 - 삭제 대상 id: {}", userId);
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));

    if (user.getProfileId() != null) {
      binaryContentCommandApi.delete(user.getProfileId());
    }

    userStatusRepository.deleteByUserId(userId);
    userRepository.deleteById(userId);
    userSessionApi.invalidate(userId);
  }
}
