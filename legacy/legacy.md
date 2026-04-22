# Legacy 분석 정리

## 대상 프로젝트

- 경로: `D:\naon_project\naon-search-agent`
- 성격: 기존 Elasticsearch 데이터 수집기 레거시 프로젝트
- 형태: 단일 Maven 모듈 기반 배치/스케줄형 수집기
- artifact 정보
  - `groupId`: `com.naon.naon_data_importer`
  - `artifactId`: `naon-data-importer`

## 이 레거시 소스가 무엇인가

이 프로젝트는 그룹웨어/메일/메신저/위키/문서관리/프로젝트/조직도 등 여러 업무 모듈의 데이터를 수집해서 Elasticsearch에 색인하는 기존 수집기다.

현재 구조의 특징은 다음과 같다.

- 수집 실행, 스케줄링, MyBatis DB 접근, Elasticsearch 처리, 사전 생성, 재색인, 벡터 파일 생성까지 한 프로젝트 안에 모두 들어있음
- 모듈별 색인 로직이 `Indexing[Module].java` 형태로 개별 클래스에 구현되어 있음
- 증분 색인은 Search Queue 테이블 기반으로 처리함
- 실제 수집 대상은 DB 기반과 HTTP 기반을 모두 지원하려는 구조임
- 운영 설정은 properties 파일, last 파일, index suffix 파일 등 파일 기반 상태 관리가 많이 들어가 있음

즉, 현재 새 프로젝트 `searchagent3` 입장에서 보면 이 레거시는 "기능은 많지만 구조가 단일 모듈에 강결합된 구형 수집기"라고 보는 것이 맞다.

## 레거시 핵심 구조

### 1. 실행 엔트리 / 스케줄링

- `com.naon.App`
  - 전체 진입점
  - 일반 색인 스케줄러와 재색인 스케줄러를 함께 시작
- `com.naon.NaonIndexer`
  - Quartz 스케줄러 등록
  - 그룹웨어, 메일, 메신저, 로그삭제, 사전생성, 사전적용 배치를 cron으로 등록
- `com.naon.scheduler.*`
  - 개별 Job 클래스
  - 실제로는 `DataImportGW` 같은 수집 실행 클래스를 호출

### 2. 수집 오케스트레이션

- `com.naon.indexing.service.DataImport`
  - 실행 인자에 따라 `gw`, `msg`, `namas` 등 분기
- `com.naon.indexing.service.DataImportGW`
  - 그룹웨어 계열 수집 총괄 오케스트레이터
  - 모듈관리 테이블에서 수집 대상 모듈을 읽음
  - 각 `ModuleType`에 대해 `Indexing[Module]` 구현체를 선택해서 실행

즉, 현재 `searchagent3`의 `CollectionOrchestrator + PluginRegistry`에 대응되는 레거시 책임은 `DataImportGW`가 맡고 있다.

### 3. 모듈별 색인 구조

- `com.naon.indexing.service.IndexingModule`
  - 모듈별 색인 인터페이스
  - `indexingFull`, `indexingQueue`, `indexingPatch`
  - DB 방식 / HTTP 방식 메서드도 따로 정의
- `com.naon.indexing.service.IndexingDefault`
  - 공통 추상 클래스
  - DB/ES 연결
  - 마지막 실행시각 조회/저장
  - 본문/첨부파일 내용 추출
  - index/update/delete 및 update-by-query 같은 ES 공통 처리
  - 벡터 파일 생성 연계
- `com.naon.indexing.service.IndexingBoard`, `IndexingDoc`, `IndexingEml`, `IndexingMsg` ...
  - 모듈별 실제 수집/증분색인/권한변경 처리 구현

즉, 레거시의 실질적인 핵심은 `IndexingDefault + Indexing[Module]` 계층이다.

### 4. 설정 / 인프라

- `com.naon.common.DataImportConfig`
  - properties 로딩
  - DB 연결 정보
  - ES 연결 정보
  - index prefix/suffix
  - 파일 추출기 종류
  - vector 사용 여부
  - last value 파일 접근
- `com.naon.config.appconfig.MyBatisAppConfig`
  - 런타임 MyBatis SqlSession 생성
  - DB 종류별 sql mapper 동적 로딩
- `com.naon.common.ElasticSearchEngine`
  - HLRC 기반 ES wrapper
  - index 생성/삭제, alias, CRUD, update-by-query, delete-by-query, snapshot backup

### 5. 운영 기능

- `com.naon.manage.*`
  - 수집 대상 모듈 관리 정보 조회
- `com.naon.dictionary.*`
  - 사용자사전/복합어/동의어/불용어/금칙어 파일 생성 및 반영
- `com.naon.reindexing.*`
  - 재색인 그룹/스케줄 관리
- `com.naon.vector.*`
  - 벡터 연동용 파일 생성

## 레거시에서 중요한 도메인 개념

이 레거시는 단순 문서 수집기라기보다 "업무 모듈별 증분 변경 반영기"에 가깝다.

중요한 개념은 다음과 같다.

- `ModuleType`
  - 어떤 업무 모듈을 수집하는지 정의
  - 예: `board`, `doc`, `smw`, `wor`, `wiki`, `eml`, `msg`, `comment`
- `CollectionType`
  - DB 기반 수집인지 HTTP 기반 수집인지 구분
- `PrcType`, `TrgtType`
  - 큐 기반 증분 처리 시 어떤 대상이 어떻게 바뀌었는지 표현
  - 예: insert, update, delete, move, restore
- `doc_box_auth`, `doc_auth`
  - 검색 권한 모델
  - 문서함 권한과 문서 자체 권한을 나눠 저장
- last value 파일
  - 모듈별 마지막 수집 시각 관리

이 도메인 개념들은 현재 새 프로젝트에도 상당 부분 재사용 가치가 있다.

## 현재 새 프로젝트에 적용 가능한 레거시 로직

### 1. 가장 먼저 가져와야 할 것

#### A. 모듈별 수집 공통 계약

레거시의 `IndexingModule` 개념은 현재 프로젝트의 플러그인 계약으로 거의 그대로 재해석 가능하다.

현재 프로젝트 적용 방향:

- 현재 `CollectorPlugin`을 더 확장해서 아래 개념을 반영
  - full 수집
  - incremental 수집
  - patch 처리
  - 지원 collection type
  - 필요 리소스(DB/HTTP/File)

즉, 지금의 단순 `collect(context)` 하나만 두기보다 레거시처럼 역할을 분리하면 이후 실제 업무 모듈 구현이 쉬워진다.

예시 방향:

- `collectFull(...)`
- `collectIncremental(...)`
- `collectPatch(...)`

또는

- `supports(mode)`
- `collect(context, mode)`

#### B. 모듈 메타정보 관리 개념

레거시의 `UnifiedSearchModuleDto`는 현재 프로젝트에서 매우 유용하다.

새 프로젝트 적용 방향:

- 외부/내부 플러그인의 런타임 설정 모델로 사용
- 항목 예시
  - moduleId
  - collectionType
  - dbConnection
  - url
  - fileCollectionType
  - fileUrl
  - certKey

이건 새 프로젝트의 `plugin-api` 쪽 또는 별도 `naonsearch-module-config` 모듈로 분리하기 좋다.

#### C. 권한 계산 서비스

레거시의 `DataAuthService`는 업무적으로 매우 중요한 자산이다.

새 프로젝트 적용 방향:

- 공통 권한 계산 모듈로 분리
- 각 업무 모듈 플러그인이 직접 권한 쿼리를 매번 구현하지 않도록 지원
- `doc_box_auth`, `doc_auth` 생성 규칙을 표준화

이 부분은 새 프로젝트에서 다음 후보 모듈로 빼는 것이 좋다.

- `naonsearch-auth`
- 또는 `naonsearch-collector-common`

#### D. 증분 수집 기준 관리

레거시는 last value 파일과 queue 테이블을 함께 사용한다.

새 프로젝트 적용 방향:

- 파일 기반 last value는 초기에 빠르게 구현할 수 있는 방식으로 재사용 가능
- 다만 장기적으로는 DB 기반 checkpoint 저장이 더 낫다

즉,

- 1차 구현: 파일 기반 checkpoint
- 2차 개선: MyBatis 기반 `collection_checkpoint` 테이블

### 2. 거의 그대로 참조 가능한 것

#### A. SQL 분리 방식

레거시의 `src/main/resource/sql/{dbms}/indexing/*.xml` 구조는 유효하다.

새 프로젝트 적용 방향:

- DBMS별 SQL mapper 분리 유지
- 다만 새 프로젝트에서는 기능별 모듈 분리 원칙에 맞춰 모듈 단위로 나누는 것이 좋다

예시:

- `naonsearch-plugin-internal-board/src/main/resources/sql/mariadb/...`
- `naonsearch-plugin-internal-board/src/main/resources/sql/oracle/...`

#### B. index mapping JSON 분리 방식

레거시의 `resource/index/index_naon_*.json` 구조도 그대로 참고 가치가 높다.

새 프로젝트 적용 방향:

- 모듈별 index schema JSON 유지
- 코어 또는 ES 모듈에서 읽어서 index 생성

예시:

- `naonsearch-elasticsearch`
  - index template loader
- 각 플러그인
  - 자기 모듈용 mapping JSON 보유

#### C. 첨부파일/본문 추출 흐름

레거시 `IndexingDefault`의 본문/첨부 추출 로직은 실무성이 높다.

핵심 포인트:

- 로컬 경로 수집
- HTTP 파일 전송 수집
- Tika/Synap/DRM 추출기 분기

새 프로젝트 적용 방향:

- 이 부분은 별도 파일 추출 서비스 모듈로 분리하는 것이 좋다
- 예시 모듈명
  - `naonsearch-content-extractor`
  - `naonsearch-file-collector`

### 3. 구조는 참고하되 그대로 가져오면 안 되는 것

#### A. 단일 모듈 집중 구조

레거시는 거의 모든 책임이 한 프로젝트에 몰려 있다.

새 프로젝트에서는 그대로 가져오면 안 된다.

반드시 분리해야 하는 영역:

- 플러그인 API
- 수집 실행 코어
- Elasticsearch 처리
- MyBatis / persistence
- 스케줄 / batch
- 권한 계산
- 사전 처리
- 벡터 처리

#### B. `switch-case` 기반 모듈 선택

`DataImportGW.importIndexingModule()`는 모듈 추가 때마다 수정이 필요하다.

새 프로젝트에서는 현재 방향대로 플러그인 등록 기반이 맞다.

즉, 레거시의 이 부분은 폐기 대상이다.

- 레거시: `switch(moduleType) -> new IndexingBoard(...)`
- 신규: `plugin.supports(sourceType)` 또는 `pluginId` 기반 선택

#### C. 파일 기반 상태관리의 과다 의존

레거시는 last value, index suffix, 사전 staging 등을 파일로 많이 관리한다.

초기에는 편하지만 운영 안정성 면에서 한계가 있다.

새 프로젝트 적용 원칙:

- checkpoint는 나중에 DB로 이전할 수 있게 인터페이스 추상화
- 현재부터 `CheckpointStore` 같은 추상 계층 두는 것이 좋음

#### D. HLRC + 신구 ES 클라이언트 혼용

레거시는 `RestHighLevelClient`와 `elasticsearch-java` 흔적이 섞여 있다.

새 프로젝트는 이미 `elasticsearch-client 9.3.4` 기준이므로,
레거시 ES wrapper는 설계만 참고하고 구현은 새 클라이언트 기준으로 다시 짜야 한다.

## 현재 `searchagent3`에 추천하는 적용 순서

### 1단계

현재 있는 구조를 아래처럼 확장

- `naonsearch-plugin-api`
  - 플러그인 실행 계약 보강
  - 수집 모드(full/incremental/patch) 반영
- `naonsearch-core`
  - 플러그인 선택/실행 오케스트레이션
- `naonsearch-plugin-internal-*`
  - 실제 업무 모듈 플러그인

### 2단계

레거시 `DataImportConfig`, `UnifiedSearchModuleDto`, `MyBatisAppConfig`를 참고해 아래 모듈 추가

- `naonsearch-persistence`
  - DB 연결
  - MyBatis mapper 공통
  - checkpoint / module config 저장

### 3단계

레거시 `ElasticSearchEngine`, index json 구조를 참고해 아래 모듈 추가

- `naonsearch-elasticsearch`
  - ES client 설정
  - index 생성/alias/mapping 관리
  - bulk update / delete / update-by-query

### 4단계

레거시 `DataAuthService`, `IndexingDefault` 파일 추출 흐름을 분리해서 추가

- `naonsearch-auth`
- `naonsearch-content-extractor`

### 5단계

레거시 Quartz 구조를 참고해 배치/증분 실행 계층 추가

- `naonsearch-batch`
  - 스케줄
  - full/incremental/patch 실행
  - 중복 실행 방지

## 신규 프로젝트에 직접 매핑한 제안

### 현재 모듈과 레거시 대응

- `naonsearch-core`
  - 레거시의 `DataImportGW`, `NaonIndexer` 중 "실행 오케스트레이션" 역할에 대응
- `naonsearch-plugin-api`
  - 레거시의 `IndexingModule`, `UnifiedSearchModuleDto` 일부 책임을 흡수할 후보
- `naonsearch-plugin-internal-sample`
  - 레거시의 `IndexingBoard` 같은 개별 모듈 구현체의 최소 예제에 해당

### 다음에 만들기 좋은 실제 모듈

- `naonsearch-elasticsearch`
  - 레거시 `ElasticSearchEngine` 대체
- `naonsearch-persistence`
  - 레거시 `MyBatisAppConfig`, DAO, module management 대체
- `naonsearch-batch`
  - 레거시 Quartz 스케줄러 대체
- `naonsearch-auth`
  - 레거시 `DataAuthService` 대체
- `naonsearch-plugin-internal-board`
  - 레거시 `IndexingBoard`를 신규 구조로 옮기는 첫 실제 예제

## 결론

레거시 프로젝트는 기능적으로는 매우 풍부하다.
하지만 구조적으로는 "단일 배치 수집기"에 가깝고, 현재 `searchagent3`가 지향하는 "기능별 모듈 분리 + 플러그인 확장형 구조"와는 맞지 않는다.

따라서 가져가는 원칙은 아래처럼 잡는 것이 맞다.

- 도메인 규칙은 가져온다
  - 모듈 유형
  - 증분 수집 개념
  - 권한 계산 규칙
  - 첨부파일/본문 처리 흐름
  - index mapping / SQL 자산 구조
- 구현 구조는 다시 설계한다
  - switch 기반 선택 제거
  - 단일 모듈 구조 제거
  - ES/DB/배치/권한/사전 기능 분리
  - 플러그인 API 중심으로 재구성

즉, 이 레거시는 "복사해서 이식할 대상"이 아니라
"도메인과 운영 규칙을 추출해서 새 구조로 재구성할 원본"으로 보는 것이 적절하다.
