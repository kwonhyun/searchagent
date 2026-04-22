package com.naon.plugin.api;

import java.util.Map;
import java.util.Objects;

/**
 * 플러그인이 수집한 단일 문서를 표현한다.
 * 코어는 이 값을 받아 향후 Elasticsearch bulk index 요청이나 후처리 파이프라인으로 전달할 수 있다.
 *
 * @param documentId 색인 문서 ID
 * @param indexName 저장 대상 Elasticsearch index 이름
 * @param source 문서 본문 데이터
 */
public record CollectedDocument(String documentId, String indexName, Map<String, Object> source) {

    /**
     * 문서 생성 시 필수값을 검증하고 source 맵을 불변 컬렉션으로 고정한다.
     * 이렇게 처리하면 플러그인 외부에서 원본 맵이 변경되어도 수집 결과가 흔들리지 않는다.
     */
    public CollectedDocument {
        Objects.requireNonNull(documentId, "documentId must not be null");
        Objects.requireNonNull(indexName, "indexName must not be null");
        Objects.requireNonNull(source, "source must not be null");
        source = Map.copyOf(source);
    }
}
