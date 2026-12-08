package com.sprint.mission.discodeit.user.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
    @Size(min = 4, max = 20, message = "올바른 이름을 입력해주세요")
    String newUsername,
    @Email(message = "올바른 이메일을 입력해주세요")
    String newEmail,
    @Size(min = 4, max = 20, message = "비밀번호는 4자 이상 20자 이하로 입력해주세요")
    String newPassword
) {
}
