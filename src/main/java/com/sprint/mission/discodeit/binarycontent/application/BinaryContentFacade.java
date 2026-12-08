package com.sprint.mission.discodeit.binarycontent.application;

import com.sprint.mission.discodeit.binarycontent.application.service.BinaryContentService;
import com.sprint.mission.discodeit.binarycontent.web.dto.BinaryContentDto;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BinaryContentFacade {

  private final BinaryContentService binaryContentService;

  public BinaryContentDto find(UUID binaryContentId) {
    return binaryContentService.find(binaryContentId);
  }

  public List<BinaryContentDto> findAllByIdIn(List<UUID> binaryContentIds) {
    return binaryContentService.findAllByIdIn(binaryContentIds);
  }

  public ResponseEntity<?> download(UUID binaryContentId) {
    return binaryContentService.download(binaryContentId);
  }
}
