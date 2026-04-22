package com.naon.plugin.internal.sample;

import com.naon.plugin.api.CollectedDocument;
import com.naon.plugin.api.CollectorPlugin;
import com.naon.plugin.api.PluginExecutionContext;
import com.naon.plugin.api.PluginKind;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
/**
 * 기본 내부 플러그인 예제 구현체다.
 * 실제 그룹웨어 연동이 들어가기 전까지 코어 수집 흐름과 플러그인 확장 구조를 검증하기 위한 샘플 역할을 한다.
 * source type이 {@code sample-groupware}일 때 고정된 테스트 문서를 하나 생성한다.
 */
public class SampleGroupwareCollectorPlugin implements CollectorPlugin {

    private static final String SUPPORTED_SOURCE_TYPE = "sample-groupware";

    @Override
    /**
     * 내부 샘플 플러그인의 고유 ID를 반환한다.
     *
     * @return 샘플 플러그인 ID
     */
    public String pluginId() {
        return "internal-sample-groupware";
    }

    @Override
    /**
     * 샘플 플러그인의 목적을 설명한다.
     *
     * @return 플러그인 설명
     */
    public String description() {
        return "기본 그룹웨어 수집 플러그인 예제";
    }

    @Override
    /**
     * 이 구현체가 내부 플러그인임을 명시한다.
     *
     * @return 내부 플러그인 종류
     */
    public PluginKind kind() {
        return PluginKind.INTERNAL;
    }

    @Override
    /**
     * 전달된 source type이 샘플 그룹웨어 타입인지 확인한다.
     *
     * @param sourceType 수집 대상 시스템 유형
     * @return 처리 가능 여부
     */
    public boolean supports(String sourceType) {
        return SUPPORTED_SOURCE_TYPE.equalsIgnoreCase(sourceType);
    }

    @Override
    /**
     * 샘플 문서 한 건을 생성한다.
     * 실제 구현에서는 그룹웨어 API 또는 DB에서 데이터를 읽어 여러 문서를 반환하게 된다.
     *
     * @param context 실행 컨텍스트
     * @return 샘플 문서 목록
     */
    public List<CollectedDocument> collect(PluginExecutionContext context) {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("sourceType", context.sourceType());
        source.put("title", "Sample groupware document");
        source.put("department", "R&D");
        source.put("collectedAt", context.collectedAt().toString());

        return List.of(new CollectedDocument("sample-groupware-1", context.targetIndex(), source));
    }
}
