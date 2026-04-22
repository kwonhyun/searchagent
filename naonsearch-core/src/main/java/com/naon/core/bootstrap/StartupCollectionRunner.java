package com.naon.core.bootstrap;

import com.naon.core.config.CollectorProperties;
import com.naon.core.plugin.PluginRegistry;
import com.naon.core.service.CollectionOrchestrator;
import com.naon.plugin.api.CollectedDocument;
import com.naon.plugin.api.CollectorPlugin;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
/**
 * 애플리케이션 기동 직후 초기 수집을 수행하는 부트스트랩 러너다.
 * 설정값에 따라 자동 수집 여부를 판단하고, 현재 등록된 플러그인 목록과 수집 결과를 로그로 남긴다.
 */
public class StartupCollectionRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupCollectionRunner.class);

    private final PluginRegistry pluginRegistry;
    private final CollectionOrchestrator collectionOrchestrator;
    private final CollectorProperties collectorProperties;

    /**
     * 기동 시 수집에 필요한 의존성을 초기화한다.
     *
     * @param pluginRegistry 플러그인 조회 레지스트리
     * @param collectionOrchestrator 수집 실행 오케스트레이터
     * @param collectorProperties 외부 설정 바인딩 객체
     */
    public StartupCollectionRunner(
            PluginRegistry pluginRegistry,
            CollectionOrchestrator collectionOrchestrator,
            CollectorProperties collectorProperties
    ) {
        this.pluginRegistry = pluginRegistry;
        this.collectionOrchestrator = collectionOrchestrator;
        this.collectorProperties = collectorProperties;
    }

    @Override
    /**
     * Spring Boot 기동 완료 후 자동 수집 로직을 수행한다.
     * 현재는 로드된 플러그인을 출력하고, 설정에 따라 sample 수집을 실행한다.
     *
     * @param args 애플리케이션 실행 인자
     */
    public void run(ApplicationArguments args) {
        List<CollectorPlugin> plugins = pluginRegistry.getAllPlugins();
        log.info("Loaded plugins: {}", plugins.stream().map(CollectorPlugin::pluginId).toList());

        if (!collectorProperties.isRunOnStartup()) {
            log.info("Startup collection is disabled.");
            return;
        }

        List<CollectedDocument> documents = collectionOrchestrator.collect(
                collectorProperties.getSourceType(),
                collectorProperties.toExecutionContext()
        );

        log.info(
                "Collected {} document(s) for sourceType='{}' targetIndex='{}'",
                documents.size(),
                collectorProperties.getSourceType(),
                collectorProperties.getTargetIndex()
        );
    }
}
