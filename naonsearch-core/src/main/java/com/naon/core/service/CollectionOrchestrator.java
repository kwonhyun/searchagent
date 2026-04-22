package com.naon.core.service;

import com.naon.core.plugin.PluginRegistry;
import com.naon.plugin.api.CollectedDocument;
import com.naon.plugin.api.CollectorPlugin;
import com.naon.plugin.api.PluginExecutionContext;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
/**
 * 수집 실행 흐름을 조율하는 서비스다.
 * source type에 맞는 플러그인을 조회하고 각 플러그인의 수집 결과를 하나의 문서 목록으로 통합한다.
 */
public class CollectionOrchestrator {

    private final PluginRegistry pluginRegistry;

    /**
     * 플러그인 레지스트리를 주입받아 오케스트레이터를 초기화한다.
     *
     * @param pluginRegistry 사용 가능한 플러그인 조회 레지스트리
     */
    public CollectionOrchestrator(PluginRegistry pluginRegistry) {
        this.pluginRegistry = pluginRegistry;
    }

    /**
     * 전달된 source type을 처리할 수 있는 모든 플러그인을 실행한다.
     *
     * @param sourceType 수집 대상 시스템 유형
     * @param context 플러그인 실행 컨텍스트
     * @return 모든 플러그인이 반환한 문서를 합친 결과
     */
    public List<CollectedDocument> collect(String sourceType, PluginExecutionContext context) {
        return pluginRegistry.findSupporting(sourceType).stream()
                .map(plugin -> collectFromPlugin(plugin, context))
                .flatMap(List::stream)
                .toList();
    }

    /**
     * 단일 플러그인 실행을 별도 메서드로 분리한 내부 헬퍼다.
     * 향후 실행 시간 측정, 예외 처리, 공통 로깅 등을 이 지점에 확장할 수 있다.
     *
     * @param plugin 실행할 플러그인
     * @param context 실행 컨텍스트
     * @return 플러그인 수집 결과
     */
    private List<CollectedDocument> collectFromPlugin(CollectorPlugin plugin, PluginExecutionContext context) {
        return plugin.collect(context);
    }
}
