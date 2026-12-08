package com.sprint.mission.discodeit.binarycontent.application.mapper;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.binarycontent.domain.BinaryContent;
import com.sprint.mission.discodeit.binarycontent.web.dto.BinaryContentDto;
import org.springframework.stereotype.Component;

@Component
public class BinaryContentMapper {

  public BinaryContentDto toDto(BinaryContent binaryContent) {
    return new BinaryContentDto(
        binaryContent.getId(),
        binaryContent.getCreatedAt(),
        binaryContent.getFileName(),
        binaryContent.getSize(),
        binaryContent.getContentType(),
        binaryContent.getStatus()
    );
  }

  public BinaryContentInfo toInfo(BinaryContent binaryContent) {
    return new BinaryContentInfo(
        binaryContent.getId(),
        binaryContent.getCreatedAt(),
        binaryContent.getFileName(),
        binaryContent.getSize(),
        binaryContent.getContentType(),
        binaryContent.getStatus()
    );
  }
}
