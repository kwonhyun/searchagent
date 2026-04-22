# naonsearch

엘라스틱 색인 데이터 수집기 기본 골격입니다. 그룹웨어 및 외부 시스템 데이터를 수집해 Elasticsearch index에 적재하는 구조를 전제로 합니다.

## 모듈

- `naonsearch-plugin-api`
  - 외부 플러그인 구현체가 의존하는 공용 SPI
- `naonsearch-plugin-internal-sample`
  - 내부 플러그인 예제
- `naonsearch-core`
  - Spring Boot 기반 실행 코어

## 실행

```bash
mvn test
mvn -pl naonsearch-core spring-boot:run
```

기본 설정은 `sample-groupware` 소스 타입에 대해 샘플 내부 플러그인을 실행합니다.

## 외부 플러그인 구현 방식

외부 시스템 연동용 플러그인은 `naonsearch-plugin-api`만 의존해서 별도 JAR로 빌드하면 됩니다.

1. `CollectorPlugin` 구현체 작성
2. `META-INF/services/com.naon.plugin.api.CollectorPlugin` 파일에 구현 클래스 FQCN 등록
3. 빌드된 JAR를 수집기 실행 classpath에 추가

예시 서비스 등록 파일:

```text
com.example.external.crm.CrmCollectorPlugin
```
