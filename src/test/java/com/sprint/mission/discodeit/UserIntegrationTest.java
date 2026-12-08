package com.sprint.mission.discodeit;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.domain.JwtRegistry;
import com.sprint.mission.discodeit.auth.infra.DiscodeitUserDetails;
import com.sprint.mission.discodeit.auth.infra.JwtTokenProvider;
import com.sprint.mission.discodeit.user.web.dto.UserCreateRequest;
import com.sprint.mission.discodeit.user.application.mapper.UserMapper;
import com.sprint.mission.discodeit.user.domain.User;
import com.sprint.mission.discodeit.user.domain.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserIntegrationTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private UserMapper userMapper;
  @Autowired
  private JwtTokenProvider jwtTokenProvider;
  @Autowired
  private JwtRegistry jwtRegistry;

  private User user;
  private String accessToken;

  @BeforeEach
  void setUp() throws Exception {
    user = userRepository.saveAndFlush(
        new User(
            "kimoo",
            "kim@gmail.com",
            "1234",
            null
        )
    );
    DiscodeitUserDetails userDetails = new DiscodeitUserDetails(
        userMapper.toInfo(user), user.getPassword()
    );
    accessToken = jwtTokenProvider.generateAccessToken(userDetails);
    String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
    jwtRegistry.registerJwtInformation(
        new JwtInformation(userDetails.getUserDto(), accessToken, refreshToken)
    );
  }

  @AfterEach
  void tearDown() {
    jwtRegistry.invalidateJwtInformationByUserId(user.getId());
  }

  @Test
  @DisplayName("유저생성 API를 호출하고 유저를 생성한다")
  void success_newUser() throws Exception {
    // given
    UserCreateRequest request = new UserCreateRequest(
        "leemoo",
        "lee@gmail.com",
        "1234"
    );

    // when, then
    String csrfToken = "test-csrf-token";
    mockMvc.perform(
            multipart("/api/users")
                .file(jsonPart("userCreateRequest", request))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .cookie(new Cookie("XSRF-TOKEN", csrfToken))
                .header("X-XSRF-TOKEN", csrfToken)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("leemoo"))
        .andExpect(jsonPath("$.email").value("lee@gmail.com"));

    assertTrue(userRepository.existsByEmail("lee@gmail.com"));
  }

  @Test
  @DisplayName("유저리스트조회 API를 호출하고 유저를 조회한다")
  void success_findAllUser() throws Exception {
    mockMvc.perform(
            get("/api/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].username", hasItem("kimoo")));
  }

  private MockMultipartFile jsonPart(String partName, Object request)
      throws Exception {
    return new MockMultipartFile(
        partName,
        "",
        MediaType.APPLICATION_JSON_VALUE,
        objectMapper.writeValueAsBytes(request)
    );
  }
}
