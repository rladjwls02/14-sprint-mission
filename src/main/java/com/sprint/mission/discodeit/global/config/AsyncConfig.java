package com.sprint.mission.discodeit.global.config;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
@EnableAsync
@Configuration
public class AsyncConfig {
    int cpuCores = Runtime.getRuntime().availableProcessors();

    @Bean(name = "cpuTaskExecutor")
    public TaskExecutor cpuTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        log.info("현재 인스턴스의 cpu 코어 갯수: {}", cpuCores);
        executor.setCorePoolSize(cpuCores / 2);
        executor.setMaxPoolSize(cpuCores);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("cpu-async-");
        executor.setTaskDecorator(threadLocalTaskDecorator());
        executor.initialize();
        return executor;
    }

    @Bean(name = "ioTaskExecutor")
    public TaskExecutor ioTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        log.info("현재 인스턴스의 cpu 코어 갯수: {}", cpuCores);
        executor.setCorePoolSize(cpuCores);
        executor.setMaxPoolSize(cpuCores * 20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("io-async-");
        executor.setTaskDecorator(threadLocalTaskDecorator());
        executor.initialize();
        return executor;
    }

    private TaskDecorator threadLocalTaskDecorator() {
        return runnable -> {
            /* 넘기기전에 MDC랑 컨텍스트홀더 정보, 객체 가져오기 */
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();
            SecurityContext securityContext = SecurityContextHolder.getContext();

            return () -> {
                try {
                    /* 홀더가 비어있지 않다면 위임받는 스레드로 복사해놓기 */
                    if (mdcContext != null) {
                        MDC.setContextMap(mdcContext);
                    }
                    SecurityContextHolder.setContext(securityContext);
                    runnable.run();
                } finally {
                    /* 마지막으로 클리어 */
                    MDC.clear();
                    SecurityContextHolder.clearContext();
                }

            };
        };
    }
}
