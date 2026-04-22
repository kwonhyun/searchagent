package com.naon.core.config;

import com.naon.plugin.api.PluginExecutionContext;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "collector")
/**
 * 수집기 실행에 필요한 외부 설정값을 바인딩한다.
 * 현재는 시작 시 실행 여부, 수집 대상 source type, target index만 관리하지만
 * 이후 배치 주기, 연결 정보, 플러그인 옵션 등으로 확장할 수 있다.
 */
public class CollectorProperties {

    private boolean runOnStartup = true;
    private String sourceType = "sample-groupware";
    private String targetIndex = "sample-index";

    /**
     * 애플리케이션 시작 직후 자동 수집을 수행할지 여부를 반환한다.
     *
     * @return 자동 수집 수행 여부
     */
    public boolean isRunOnStartup() {
        return runOnStartup;
    }

    /**
     * 애플리케이션 시작 시 자동 수집 수행 여부를 설정한다.
     *
     * @param runOnStartup 자동 수집 수행 여부
     */
    public void setRunOnStartup(boolean runOnStartup) {
        this.runOnStartup = runOnStartup;
    }

    /**
     * 현재 실행 대상 source type을 반환한다.
     *
     * @return 수집 대상 시스템 유형
     */
    public String getSourceType() {
        return sourceType;
    }

    /**
     * 현재 실행 대상 source type을 설정한다.
     *
     * @param sourceType 수집 대상 시스템 유형
     */
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 수집 결과를 저장할 target index 이름을 반환한다.
     *
     * @return Elasticsearch index 이름
     */
    public String getTargetIndex() {
        return targetIndex;
    }

    /**
     * 수집 결과를 저장할 target index 이름을 설정한다.
     *
     * @param targetIndex Elasticsearch index 이름
     */
    public void setTargetIndex(String targetIndex) {
        this.targetIndex = targetIndex;
    }

    /**
     * 현재 설정값을 바탕으로 플러그인 실행 컨텍스트를 생성한다.
     *
     * @return 플러그인 실행 컨텍스트
     */
    public PluginExecutionContext toExecutionContext() {
        return new PluginExecutionContext(sourceType, targetIndex, Map.of(), null);
    }
}
