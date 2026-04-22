package com.naon.plugin.api;

/**
 * 플러그인의 제공 형태를 구분한다.
 * 내부 플러그인은 프로젝트 모듈로 함께 배포되고,
 * 외부 플러그인은 별도 JAR로 제공되어 런타임에 결합된다.
 */
public enum PluginKind {
    /**
     * 프로젝트 내부 모듈로 제공되는 플러그인이다.
     */
    INTERNAL,
    /**
     * 별도 JAR 형태로 외부에서 제공되는 플러그인이다.
     */
    EXTERNAL
}
