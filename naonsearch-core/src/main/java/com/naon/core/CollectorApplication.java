package com.naon.core;

import com.naon.core.config.CollectorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = "com.naon")
@EnableConfigurationProperties(CollectorProperties.class)
/**
 * 수집기 애플리케이션의 시작점이다.
 * Spring Boot 컨테이너를 기동하고 코어 서비스, 내부 플러그인, 설정 객체를 함께 초기화한다.
 */
public class CollectorApplication {

    /**
     * 애플리케이션을 실행한다.
     *
     * @param args 실행 인자
     */
    public static void main(String[] args) {
        SpringApplication.run(CollectorApplication.class, args);
    }
}
