package com.sprint.mission.discodeit.message.application;

import com.sprint.mission.discodeit.message.application.service.MessageService;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCreateCommand;
import com.sprint.mission.discodeit.global.common.PageResponse;
import com.sprint.mission.discodeit.message.web.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.message.web.dto.MessageDto;
import com.sprint.mission.discodeit.message.web.dto.MessageUpdateRequest;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageFacade {

  private final MessageService messageService;

  public MessageDto create(MessageCreateRequest messageCreateRequest,
      List<BinaryContentCreateCommand> binaryContentCreateCommands) {
    return messageService.create(messageCreateRequest, binaryContentCreateCommands);
  }

  public MessageDto update(UUID messageId, MessageUpdateRequest request) {
    return messageService.update(messageId, request);
  }

  public void delete(UUID messageId) {
    messageService.delete(messageId);
  }

  public PageResponse<MessageDto> findAllByChannelId(UUID channelId, int page) {
    return messageService.findAllByChannelId(channelId, page);
  }
}
