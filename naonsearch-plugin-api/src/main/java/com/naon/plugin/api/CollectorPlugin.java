package com.naon.plugin.api;

import java.util.List;

/**
 * 수집 플러그인의 공통 계약을 정의한다.
 * 내부 플러그인은 Spring Bean으로 등록되어 코어에서 주입받아 사용하고,
 * 외부 플러그인은 별도 JAR로 배포된 뒤 {@link java.util.ServiceLoader}를 통해 동적으로 로딩된다.
 * 구현체는 자신이 처리할 수 있는 source type을 선언하고,
 * 해당 source type에 대한 문서 수집 결과를 반환해야 한다.
 */
public interface CollectorPlugin {

    /**
     * 플러그인을 식별하는 고유 ID를 반환한다.
     * 로그 출력, 중복 제거, 운영 식별자 용도로 사용된다.
     *
     * @return 플러그인 고유 ID
     */
    String pluginId();

    /**
     * 플러그인의 역할과 용도를 설명하는 문자열을 반환한다.
     * 운영 화면 또는 로그에서 사람이 읽을 수 있는 설명으로 사용하기 위한 확장 포인트다.
     *
     * @return 플러그인 설명
     */
    default String description() {
        return "";
    }

    /**
     * 플러그인 종류를 반환한다.
     * 기본값은 외부 플러그인이며, 내부 플러그인은 구현체에서 명시적으로 변경한다.
     *
     * @return 플러그인 종류
     */
    default PluginKind kind() {
        return PluginKind.EXTERNAL;
    }

    /**
     * 현재 플러그인이 전달받은 source type을 처리할 수 있는지 판단한다.
     *
     * @param sourceType 수집 대상 시스템 유형
     * @return 처리 가능하면 {@code true}, 아니면 {@code false}
     */
    boolean supports(String sourceType);

    /**
     * 실제 수집을 수행하고 Elasticsearch 색인 대상 문서를 반환한다.
     *
     * @param context 실행 시점의 수집 대상 정보와 옵션
     * @return 색인 가능한 문서 목록
     */
    List<CollectedDocument> collect(PluginExecutionContext context);
}
