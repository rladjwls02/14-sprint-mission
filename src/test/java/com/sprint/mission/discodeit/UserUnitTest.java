package com.sprint.mission.discodeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.sprint.mission.discodeit.auth.api.UserSessionApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCommandApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentQueryApi;
import com.sprint.mission.discodeit.user.web.dto.UserCreateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserDto;
import com.sprint.mission.discodeit.user.web.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.user.domain.exception.EmailAlreadyExistsException;
import com.sprint.mission.discodeit.user.domain.exception.UserNotFoundException;
import com.sprint.mission.discodeit.user.application.service.BasicUserService;
import com.sprint.mission.discodeit.user.application.mapper.UserMapper;
import com.sprint.mission.discodeit.user.domain.User;
import com.sprint.mission.discodeit.user.domain.UserRepository;
import com.sprint.mission.discodeit.user.domain.UserStatusRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserUnitTest {
  @Mock
  private UserRepository userRepository;
  @Mock
  private UserStatusRepository userStatusRepository;
  @Mock
  private BinaryContentQueryApi binaryContentQueryApi;
  @Mock
  private BinaryContentCommandApi binaryContentCommandApi;
  @Mock
  private UserSessionApi userSessionApi;
  @Mock
  private PasswordEncoder passwordEncoder;

  private BasicUserService userService;

  @BeforeEach
  void setUp() {
    userService = new BasicUserService(
        userRepository,
        userStatusRepository,
        binaryContentCommandApi,
        new UserMapper(userSessionApi, binaryContentQueryApi),
        passwordEncoder,
        userSessionApi
    );
  }

  @Test
  @DisplayName("정상적인 입력을 받은 유저는 생성이 된다")
  void success_newUser_correctRequest() {
    //given
    UserCreateRequest userCreateRequest = new UserCreateRequest(
        "Kimoo",
        "kim@gmail.com",
        "1234"
    );
    given(userRepository.save(any(User.class)))
        .willAnswer(returnsFirstArg());
    //when
    UserDto userDto = userService.create(userCreateRequest, Optional.empty());

    //then
    assertEquals("Kimoo", userDto.username());
    assertEquals("kim@gmail.com", userDto.email());
  }

  @Test
  @DisplayName("중복된 이메일로 유저를 생성하면 회원가입에 실패한다")
  void fial_newUser_DuplicatedEmail() {
    //given
    UserCreateRequest userCreateRequest = new UserCreateRequest(
        "Kimoo",
        "kim@gmail.com",
        "1234"
    );
    given(userRepository.existsByEmail("kim@gmail.com"))
        .willReturn(true);
    //when,then
    assertThrows(
        EmailAlreadyExistsException.class,
        () -> userService.create(userCreateRequest, Optional.empty())
    );
  }

  @Test
  @DisplayName("정상적인 업데이트 요청을 받으면 유저를 업데이트 한다.")
  void success_updateUser_CorrectRequest() {
    //given
    UUID uuid = UUID.randomUUID();
    User target = new User(
        "kimoo",
        "kim@gmail.com",
        "1234",
        null
    );

    UserUpdateRequest userUpdateRequest = new UserUpdateRequest(
        "newKimoo",
        "newkim@gmail.com",
        "new1234"
    );

    given(userRepository.findById(uuid))
        .willReturn(Optional.of(target));
    given(userRepository.existsByUsername("newKimoo"))
        .willReturn(false);
    given(userRepository.existsByEmail("newkim@gmail.com"))
        .willReturn(false);
    //when
    UserDto dto = userService.update(uuid, userUpdateRequest, Optional.empty());

    //then
    assertEquals("newKimoo", dto.username());
    assertEquals("newkim@gmail.com", dto.email());
  }

  @Test
  @DisplayName("이미 존재하는 이메일로 업데이트 요청시 업데이트에 실패한다.")
  void fail_updateUser_DuplicatedEmail() {
    //given
    UUID uuid = UUID.randomUUID();
    User target = new User(
        "kimoo",
        "kim@gmail.com",
        "1234",
        null
    );

    User other = new User(
        "leemoo",
        "leemoo@gmail.com",
        "1234",
        null
    );

    UserUpdateRequest userUpdateRequest = new UserUpdateRequest(
        "newKimoo",
        "leemoo@gmail.com",
        "new1234"
    );

    given(userRepository.findById(uuid))
        .willReturn(Optional.of(target));
    given(userRepository.existsByEmail(other.getEmail()))
        .willReturn(true);
    //when,then
    assertThrows(EmailAlreadyExistsException.class,
        () -> userService.update(uuid, userUpdateRequest, Optional.empty()));
  }

  @Test
  @DisplayName("정상적인 유저삭제 요청을 받으면 유저를 삭제한다.")
  void success_deleteUser_CorrectRequest() {
    //given
    User target = new User(
        "kimoo",
        "kim@gmail.com",
        "1234",
        null
    );

    given(userRepository.findById(target.getId()))
        .willReturn(Optional.of(target));

    //when
    userService.delete(target.getId());

    //then
    then(userRepository).should().deleteById(target.getId());
    then(userSessionApi).should().invalidate(target.getId());
  }

  @Test
  @DisplayName("존재하지 않는 유저삭제 요청을 받으면 예외를 반환한다.")
  void fail_deleteUser_noUser() {
    //given
    UUID uuid = UUID.randomUUID();

    given(userRepository.findById(uuid))
        .willReturn(Optional.empty());

    //when,then
    assertThrows(UserNotFoundException.class,
        () -> userService.delete(uuid));
  }
}
