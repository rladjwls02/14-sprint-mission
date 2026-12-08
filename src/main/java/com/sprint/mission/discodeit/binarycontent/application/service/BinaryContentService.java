package com.sprint.mission.discodeit.binarycontent.application.service;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCommandApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentQueryApi;
import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentStatus;
import com.sprint.mission.discodeit.binarycontent.web.dto.BinaryContentDto;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

public interface BinaryContentService extends BinaryContentQueryApi, BinaryContentCommandApi {

  BinaryContentDto find(UUID binaryContentId);

  List<BinaryContentDto> findAllByIdIn(List<UUID> binaryContentIds);

  ResponseEntity<?> download(UUID binaryContentId);

  BinaryContentDto updateStatus(UUID binaryContentId, BinaryContentStatus status);
}
