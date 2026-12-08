package com.sprint.mission.discodeit.message.web.dto;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.user.api.UserInfo;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MessageDto(
    UUID id,
    Instant createdAt,
    Instant updatedAt,
    String content,
    UUID channelId,
    UUID authorId,
    List<UUID> attachmentIds,
    List<BinaryContentInfo> attachments,
    UserInfo author
) {
}
