package com.naon.core.plugin;

import com.naon.plugin.api.CollectorPlugin;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import org.springframework.stereotype.Component;

@Component
/**
 * 사용 가능한 플러그인을 통합 관리하는 레지스트리다.
 * Spring이 주입한 내부 플러그인과 ServiceLoader로 찾은 외부 플러그인을 하나의 목록으로 합쳐 제공한다.
 */
public class PluginRegistry {

    private final List<CollectorPlugin> internalPlugins;
    private final ClassLoader classLoader;

    /**
     * 내부 플러그인 목록과 외부 플러그인 탐색용 클래스 로더를 초기화한다.
     *
     * @param internalPlugins Spring 컨테이너에 등록된 내부 플러그인 목록
     */
    public PluginRegistry(List<CollectorPlugin> internalPlugins) {
        this.internalPlugins = List.copyOf(internalPlugins);
        this.classLoader = Thread.currentThread().getContextClassLoader();
    }

    /**
     * 내부 플러그인과 외부 플러그인을 합친 전체 플러그인 목록을 반환한다.
     * 동일한 pluginId가 존재하면 내부 플러그인을 우선한다.
     *
     * @return 전체 플러그인 목록
     */
    public List<CollectorPlugin> getAllPlugins() {
        Map<String, CollectorPlugin> plugins = new LinkedHashMap<>();

        for (CollectorPlugin plugin : internalPlugins) {
            plugins.put(plugin.pluginId(), plugin);
        }

        for (CollectorPlugin plugin : loadExternalPlugins()) {
            plugins.putIfAbsent(plugin.pluginId(), plugin);
        }

        return List.copyOf(plugins.values());
    }

    /**
     * 지정한 source type을 처리할 수 있는 플러그인만 필터링한다.
     *
     * @param sourceType 수집 대상 시스템 유형
     * @return 처리 가능한 플러그인 목록
     */
    public List<CollectorPlugin> findSupporting(String sourceType) {
        return getAllPlugins().stream()
                .filter(plugin -> plugin.supports(sourceType))
                .toList();
    }

    /**
     * ServiceLoader를 통해 외부 플러그인 구현체를 탐색한다.
     *
     * @return 외부 플러그인 목록
     */
    private List<CollectorPlugin> loadExternalPlugins() {
        List<CollectorPlugin> plugins = new ArrayList<>();
        ServiceLoader.load(CollectorPlugin.class, classLoader).forEach(plugins::add);
        return plugins;
    }
}
