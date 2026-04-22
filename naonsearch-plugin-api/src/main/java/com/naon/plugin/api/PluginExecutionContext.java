package com.naon.plugin.api;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * 플러그인 실행 시 전달되는 컨텍스트 객체다.
 * source type, 대상 index, 실행 옵션, 수집 시각을 함께 보관하여
 * 플러그인이 외부 시스템 접근과 문서 생성에 필요한 최소 실행 정보를 일관되게 받을 수 있게 한다.
 *
 * @param sourceType 수집 대상 시스템 유형
 * @param targetIndex 색인 대상 Elasticsearch index 이름
 * @param options 플러그인별 확장 옵션
 * @param collectedAt 수집 실행 시각
 */
public record PluginExecutionContext(
        String sourceType,
        String targetIndex,
        Map<String, Object> options,
        Instant collectedAt
) {

    /**
     * 컨텍스트 생성 시 필수값을 보정한다.
     * options가 없으면 빈 맵으로 초기화하고,
     * collectedAt이 없으면 현재 시각을 기본값으로 사용한다.
     */
    public PluginExecutionContext {
        Objects.requireNonNull(sourceType, "sourceType must not be null");
        Objects.requireNonNull(targetIndex, "targetIndex must not be null");
        options = options == null ? Map.of() : Map.copyOf(options);
        collectedAt = collectedAt == null ? Instant.now() : collectedAt;
    }

    /**
     * 추가 옵션 없이 기본 실행 컨텍스트를 만드는 편의 메서드다.
     *
     * @param sourceType 수집 대상 시스템 유형
     * @param targetIndex 색인 대상 index 이름
     * @return 기본 옵션이 적용된 실행 컨텍스트
     */
    public static PluginExecutionContext of(String sourceType, String targetIndex) {
        return new PluginExecutionContext(sourceType, targetIndex, Map.of(), Instant.now());
    }
}
