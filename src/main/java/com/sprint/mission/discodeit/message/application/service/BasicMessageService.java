package com.sprint.mission.discodeit.message.application.service;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCommandApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCreateCommand;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentQueryApi;
import com.sprint.mission.discodeit.channel.api.ChannelQueryApi;
import com.sprint.mission.discodeit.global.common.PageResponse;
import com.sprint.mission.discodeit.message.api.event.MessageCreatedEvent;
import com.sprint.mission.discodeit.message.application.mapper.MessageMapper;
import com.sprint.mission.discodeit.message.domain.Message;
import com.sprint.mission.discodeit.message.domain.MessageAttachments;
import com.sprint.mission.discodeit.message.domain.MessageAttachmentsRepository;
import com.sprint.mission.discodeit.message.domain.MessageRepository;
import com.sprint.mission.discodeit.message.domain.exception.MessageNotFoundException;
import com.sprint.mission.discodeit.message.web.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.message.web.dto.MessageDto;
import com.sprint.mission.discodeit.message.web.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.user.api.UserInfo;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class BasicMessageService implements MessageService {

  private final MessageRepository messageRepository;
  private final MessageAttachmentsRepository messageAttachmentsRepository;
  private final ChannelQueryApi channelQueryApi;
  private final UserQueryApi userQueryApi;
  private final BinaryContentQueryApi binaryContentQueryApi;
  private final BinaryContentCommandApi binaryContentCommandApi;
  private final MessageMapper messageMapper;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  @PreAuthorize("#messageCreateRequest.authorId() == principal.userDto.id()")
  @Transactional
  public MessageDto create(MessageCreateRequest messageCreateRequest,
      List<BinaryContentCreateCommand> binaryContentCreateCommands) {
    log.info("메시지 생성 요청 - 채널아이디: {} 유저아이디: {} 첨부파일 수: {}",
        messageCreateRequest.channelId(), messageCreateRequest.authorId(),
        binaryContentCreateCommands.size());
    UUID channelId = messageCreateRequest.channelId();
    UUID authorId = messageCreateRequest.authorId();

    channelQueryApi.validateExists(channelId);
    userQueryApi.validateExists(authorId);

    List<BinaryContentInfo> attachments = binaryContentCreateCommands.stream()
        .map(binaryContentCommandApi::create)
        .toList();

    Message message = new Message(
        messageCreateRequest.content(),
        channelId,
        authorId
    );
    Message target = messageRepository.save(message);
    messageAttachmentsRepository.saveAll(attachments.stream()
        .map(attachment -> new MessageAttachments(target.getId(), attachment.id()))
        .toList());

    UserInfo author = resolveAuthor(target.getAuthorId());
    String channelName = channelQueryApi.findInfo(channelId)
        .map(channelInfo -> channelInfo.name())
        .orElse(null);

    eventPublisher.publishEvent(new MessageCreatedEvent(
        target.getId(),
        channelId,
        channelName,
        authorId,
        author != null ? author.username() : null,
        target.getContent()
    ));
    return messageMapper.toDto(target, attachments, resolveAuthor(target.getAuthorId()));
  }

  @Override
  @Transactional(readOnly = true)
  public MessageDto find(UUID messageId) {
    return messageRepository.findById(messageId)
        .map(this::toDto)
        .orElseThrow(() -> new MessageNotFoundException(messageId));
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<MessageDto> findAllByChannelId(UUID channelId, int page) {
    Slice<MessageDto> messages = messageRepository.findAllByChannelId(
            channelId, PageRequest.of(page, 50, Sort.by("createdAt").descending()))
        .map(this::toDto);
    return new PageResponse<>(
        messages.getContent(), messages.getNumber(), messages.getSize(), null);
  }

  @Override
  @PreAuthorize("!@messageRepository.existsById(#messageId) or @messageRepository.existsByIdAndAuthorId(#messageId, principal.userDto.id())")
  @Transactional
  public MessageDto update(UUID messageId, MessageUpdateRequest request) {
    log.info("메시지 업데이트 요청 - 메세지아이디: {}", messageId);
    String newContent = request.newContent();
    Message message = messageRepository.findById(messageId)
        .orElseThrow(() -> new MessageNotFoundException(messageId));
    message.update(newContent);
    return toDto(message);
  }

  @Override
  @PreAuthorize("!@messageRepository.existsById(#messageId) or @messageRepository.existsByIdAndAuthorId(#messageId, principal.userDto.id())")
  @Transactional
  public void delete(UUID messageId) {
    log.info("메시지 삭제 요청 - 메세지아이디: {}", messageId);
    Message message = messageRepository.findById(messageId)
        .orElseThrow(() -> new MessageNotFoundException(messageId));

    List<MessageAttachments> attachments = messageAttachmentsRepository.findAllByMessageId(messageId);
    attachments.forEach(attachment -> binaryContentCommandApi.delete(attachment.getAttachmentId()));
    messageAttachmentsRepository.deleteAllByMessageId(messageId);

    messageRepository.delete(message);
  }

  private MessageDto toDto(Message message) {
    return messageMapper.toDto(
        message,
        resolveAttachments(message.getId()),
        resolveAuthor(message.getAuthorId())
    );
  }

  private List<BinaryContentInfo> resolveAttachments(UUID messageId) {
    List<UUID> attachmentIds = messageAttachmentsRepository.findAllByMessageId(messageId).stream()
        .map(MessageAttachments::getAttachmentId)
        .toList();
    if (attachmentIds.isEmpty()) {
      return List.of();
    }
    return binaryContentQueryApi.findAllInfosByIdIn(attachmentIds);
  }

  private UserInfo resolveAuthor(UUID authorId) {
    if (authorId == null) {
      return null;
    }
    return userQueryApi.findInfo(authorId).orElse(null);
  }
}
