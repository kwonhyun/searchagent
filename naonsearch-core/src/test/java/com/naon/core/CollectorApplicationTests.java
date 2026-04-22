package com.naon.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.naon.core.service.CollectionOrchestrator;
import com.naon.plugin.api.CollectedDocument;
import com.naon.plugin.api.PluginExecutionContext;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "collector.run-on-startup=false")
/**
 * 코어 애플리케이션의 기본 통합 테스트다.
 * 내부 샘플 플러그인이 정상 등록되고 오케스트레이터를 통해 수집 결과를 반환하는지 검증한다.
 */
class CollectorApplicationTests {

    @Autowired
    private CollectionOrchestrator collectionOrchestrator;

    @Test
    /**
     * 샘플 내부 플러그인이 문서 1건을 생성하는지 검증한다.
     */
    void sampleInternalPluginCollectsDocuments() {
        List<CollectedDocument> documents = collectionOrchestrator.collect(
                "sample-groupware",
                PluginExecutionContext.of("sample-groupware", "test-index")
        );

        assertThat(documents).hasSize(1);
        assertThat(documents.get(0).indexName()).isEqualTo("test-index");
        assertThat(documents.get(0).source()).containsEntry("title", "Sample groupware document");
    }
}
