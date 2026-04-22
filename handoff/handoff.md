# Handoff

## 현재 상태 요약

- 프로젝트는 `AGENTS.md` 기준으로 Elasticsearch 색인 데이터 수집기 골격까지 구성됨
- 레거시 프로젝트 `D:\naon_project\naon-search-agent` 분석까지 완료했고, 결과를 `legacy/legacy.md`에 정리해둠
- 기술 기준
  - Java 17
  - Spring Boot 4.0.3
  - Elasticsearch Java Client 9.3.4
  - MyBatis 3.5.11
  - Maven 3.9.15
- 멀티 모듈 Maven 구조가 생성되어 있음

## 현재 모듈 구성

- `naonsearch-plugin-api`
  - 플러그인 공통 규약 모듈
  - 외부 플러그인 JAR 구현 시 이 모듈만 의존하면 됨
  - 핵심 클래스
    - `com.naon.plugin.api.CollectorPlugin`
    - `com.naon.plugin.api.PluginExecutionContext`
    - `com.naon.plugin.api.CollectedDocument`
    - `com.naon.plugin.api.PluginKind`

- `naonsearch-plugin-internal-sample`
  - 내부 플러그인 샘플 모듈
  - `sample-groupware` source type 처리 예제 포함
  - 핵심 클래스
    - `com.naon.plugin.internal.sample.SampleGroupwareCollectorPlugin`

- `naonsearch-core`
  - 실제 수집기 실행 코어
  - Spring Boot 애플리케이션, 설정 바인딩, 플러그인 레지스트리, 수집 오케스트레이션 포함
  - 핵심 클래스
    - `com.naon.core.CollectorApplication`
    - `com.naon.core.config.CollectorProperties`
    - `com.naon.core.plugin.PluginRegistry`
    - `com.naon.core.service.CollectionOrchestrator`
    - `com.naon.core.bootstrap.StartupCollectionRunner`

## 중요한 결정 사항

- 모듈 디렉터리명과 artifactId는 `naonsearch-*` 규칙 사용
- `groupId`는 `com.naon`
- 패키지명은 `com.naon...`으로 시작
- 사용자 요청에 따라 패키지 중간에 `naonsearch`를 넣지 않음
  - 예시
    - `com.naon.core`
    - `com.naon.plugin.api`
    - `com.naon.plugin.internal.sample`
- 클래스와 메서드에는 역할 설명용 Javadoc 주석을 상세하게 추가해둠

## 현재 동작 방식

- 내부 플러그인은 Spring Bean으로 등록되어 자동 수집 대상에 포함됨
- 외부 플러그인은 `ServiceLoader` 기반으로 확장 가능하도록 설계됨
- 시작 시 `collector.run-on-startup=true`이면 샘플 수집이 실행됨
- 현재는 실제 Elasticsearch 적재는 아직 없음
  - 현재 단계는 "플러그인 수집 결과를 생성하고 묶는 골격"까지 구현된 상태
- 레거시 분석 결과, 기존 시스템은 단일 모듈 안에 수집/배치/MyBatis/ES/사전/재색인/벡터가 모두 들어있는 구조였음
- 신규 프로젝트는 레거시 기능을 그대로 복사하지 않고, 기능별 모듈과 플러그인 구조로 재구성하는 방향으로 판단함

## 빌드 및 검증 방법

`AGENTS.md`에 명시된 경로 기준으로 검증함.

- `JAVA_HOME`
  - `E:\jdk\jdk17-azul`
- Maven
  - `D:\naon_project\search-maven\apache-maven-3.9.15\bin\mvn.cmd`

실행한 검증 명령:

```powershell
$env:JAVA_HOME='E:\jdk\jdk17-azul'
$env:Path = "$env:JAVA_HOME\bin;D:\naon_project\search-maven\apache-maven-3.9.15\bin;" + $env:Path
& 'D:\naon_project\search-maven\apache-maven-3.9.15\bin\mvn.cmd' clean test
```

검증 결과:

- `BUILD SUCCESS`
- 테스트 1건 통과

## 레거시 분석 결과 요약

분석 대상:

- `D:\naon_project\naon-search-agent`

분석 문서:

- [legacy/legacy.md](/D:/naon_project/searchagent3/legacy/legacy.md)

핵심 판단:

- 레거시는 단일 배치 수집기 구조임
- 실행/스케줄링은 `App`, `NaonIndexer`, `scheduler/*`
- 수집 오케스트레이션은 `DataImport`, `DataImportGW`
- 모듈별 실제 처리 로직은 `IndexingModule`, `IndexingDefault`, `Indexing[Module]`
- 설정/연결은 `DataImportConfig`, `MyBatisAppConfig`, `ElasticSearchEngine`
- 운영 기능으로 재색인, 사전 생성/적용, 벡터 파일 생성까지 포함

신규 프로젝트에 재활용 가치가 높은 레거시 개념:

- 모듈별 수집 계약
- full / incremental / patch 처리 개념
- 모듈 메타정보(`UnifiedSearchModuleDto` 성격)
- 권한 계산 규칙(`doc_box_auth`, `doc_auth`)
- DBMS별 MyBatis SQL 분리 구조
- 모듈별 Elasticsearch index mapping JSON 구조
- 첨부파일/본문 추출 흐름

그대로 가져오면 안 되는 레거시 요소:

- 단일 모듈 집중 구조
- `switch-case` 기반 모듈 선택
- 파일 기반 상태 관리 과다 의존
- 구/신 Elasticsearch 클라이언트 혼용

## 현재 남아 있는 큰 작업

아직 구현되지 않은 핵심 기능은 아래와 같음.

- 실제 Elasticsearch 연결 및 bulk index 처리
- MyBatis 연동
- 수집 이력 / 상태 저장
- 증분 수집 기준 관리
- 외부 플러그인 JAR 적재 방식 구체화
- 플러그인 실행 계약을 full/incremental/patch 관점으로 확장
- 모듈 메타정보/런타임 설정 모델 설계
- 권한 계산 공통 서비스 설계
- 운영용 API 또는 관리 기능
- 실제 업무 시스템용 내부 플러그인 추가

## 다음에 추가하기 좋은 모듈 후보

- `naonsearch-elasticsearch`
  - Elasticsearch client 설정, index 생성, bulk 적재
- `naonsearch-persistence`
  - MyBatis mapper, 수집 이력, 작업 상태 저장
- `naonsearch-batch`
  - 스케줄링, 재시도, 증분 수집 제어
- `naonsearch-auth`
  - 레거시 `DataAuthService` 성격의 권한 계산 공통화
- `naonsearch-content-extractor`
  - 첨부파일/본문 추출 공통화
- `naonsearch-plugin-internal-*`
  - 그룹웨어/전자결재/게시판 등 실제 내부 시스템 플러그인

## 추천 다음 순서

현재 기준으로는 아래 순서가 가장 자연스럽다.

1. `naonsearch-plugin-api` 확장
   - 단순 `collect(context)`에서 full/incremental/patch 구분 가능한 계약으로 보강
2. `naonsearch-elasticsearch` 추가
   - ES client 설정, bulk 저장, index 생성/alias 처리
3. `naonsearch-persistence` 추가
   - MyBatis 공통 설정, module config, checkpoint 저장
4. `naonsearch-plugin-internal-board` 같은 실제 내부 플러그인 1개 추가
   - 레거시 `IndexingBoard`를 신규 구조로 옮기는 첫 기준점

## 참고 파일

- 루트 설정: [pom.xml](/D:/naon_project/searchagent3/pom.xml)
- API 규약: [CollectorPlugin.java](/D:/naon_project/searchagent3/naonsearch-plugin-api/src/main/java/com/naon/plugin/api/CollectorPlugin.java)
- 코어 시작점: [CollectorApplication.java](/D:/naon_project/searchagent3/naonsearch-core/src/main/java/com/naon/core/CollectorApplication.java)
- 플러그인 레지스트리: [PluginRegistry.java](/D:/naon_project/searchagent3/naonsearch-core/src/main/java/com/naon/core/plugin/PluginRegistry.java)
- 수집 실행 서비스: [CollectionOrchestrator.java](/D:/naon_project/searchagent3/naonsearch-core/src/main/java/com/naon/core/service/CollectionOrchestrator.java)
- 샘플 내부 플러그인: [SampleGroupwareCollectorPlugin.java](/D:/naon_project/searchagent3/naonsearch-plugin-internal-sample/src/main/java/com/naon/plugin/internal/sample/SampleGroupwareCollectorPlugin.java)
- 레거시 분석 문서: [legacy/legacy.md](/D:/naon_project/searchagent3/legacy/legacy.md)

## 다음 작업을 이어갈 때 예시 지시

다음처럼 지시하면 바로 이어서 작업 가능함.

- `handoff/handoff.md 기준으로 이어서 naonsearch-elasticsearch 모듈 추가하고 실제 bulk index 처리 붙여줘.`
- `handoff/handoff.md 보고 MyBatis 기반 수집 이력 저장 모듈 설계하고 구현해줘.`
- `handoff/handoff.md 기준으로 외부 플러그인 JAR 로딩 방식을 구체화해줘.`
- `handoff/handoff.md 참고해서 실제 그룹웨어용 내부 플러그인 모듈 하나 추가해줘.`
- `handoff/handoff.md 보고 현재 구조를 기준으로 전체 멀티모듈 아키텍처 확장안부터 설계해줘.`
- `handoff/handoff.md와 legacy/legacy.md 기준으로 plugin-api를 full/incremental/patch 구조로 확장해줘.`
- `handoff/handoff.md와 legacy/legacy.md를 보고 naonsearch-persistence 모듈부터 추가해서 MyBatis 공통 설정과 checkpoint 저장 구조를 만들어줘.`
- `handoff/handoff.md와 legacy/legacy.md 기준으로 레거시 IndexingBoard를 신규 플러그인 구조로 옮길 설계부터 해줘.`
- `handoff/handoff.md와 legacy/legacy.md 참고해서 naonsearch-auth 모듈 설계하고 권한 계산 공통 인터페이스를 만들어줘.`

## 다음에 바로 이어서 쓰기 좋은 지시어

아래 문장을 그대로 다음 요청으로 쓰면 바로 이어서 작업 가능함.

`handoff/handoff.md와 legacy/legacy.md 기준으로 이어서 naonsearch-elasticsearch 모듈부터 구현해줘. 레거시 ElasticSearchEngine에서 가져갈 개념만 반영하고, 구현은 elasticsearch-client 9.3.4 기준으로 새로 작성해줘.`
