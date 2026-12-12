package com.sprint.mission.discodeit.binarycontent.application.listener;

import com.sprint.mission.discodeit.binarycontent.api.event.BinaryContentCreatedEvent;
import com.sprint.mission.discodeit.binarycontent.application.service.BinaryContentService;
import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentStatus;
import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class BinaryContentEventListener {
    private final BinaryContentStorage binaryContentStorage;
    private final BinaryContentService binaryContentService;

    @Async("ioTaskExecutor")
    @TransactionalEventListener /* default가 afterCommit, 일단 db에 컨텐츠 커밋 트랜잭션 닫혀야 실행 = 트랜잭션 분리 */
    public void on(BinaryContentCreatedEvent event) {
        try {
            binaryContentStorage.put(event.binaryContentId(), event.bytes());
            binaryContentService.updateStatus(event.binaryContentId(), BinaryContentStatus.SUCCESS);
        } catch (Exception e) {
            log.error("바이너리 데이터 저장 실패 - id={}", event.binaryContentId(), e);
            binaryContentService.updateStatus(event.binaryContentId(), BinaryContentStatus.FAIL);
        }
    }

}
