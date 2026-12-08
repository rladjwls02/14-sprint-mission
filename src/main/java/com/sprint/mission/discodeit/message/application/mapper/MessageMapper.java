package com.sprint.mission.discodeit.message.application.mapper;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.message.domain.Message;
import com.sprint.mission.discodeit.message.web.dto.MessageDto;
import com.sprint.mission.discodeit.user.api.UserInfo;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MessageMapper {

  public MessageDto toDto(Message message, List<BinaryContentInfo> attachments, UserInfo author) {
    return new MessageDto(
        message.getId(),
        message.getCreatedAt(),
        message.getUpdatedAt(),
        message.getContent(),
        message.getChannelId(),
        message.getAuthorId(),
        attachments.stream().map(BinaryContentInfo::id).toList(),
        attachments,
        author
    );
  }
}
