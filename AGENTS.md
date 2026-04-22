## 개발 대상
- 엘라스틱 색인 데이터 수집기
- 그룹웨어 및 시스템의 데이터를 수집하여 엘라스틱의 index에 색인하는 프로그램.

## 기술스택
1. java : 17
  - home : E:\jdk\jdk-17.0.12+7
2. spring-boot : 4.0.3
3. elasticsearch-client : 9.3.4
4. mybatis : 3.5.11
5. apache maven : 3.9.15
  - home : D:\naon_project\search-maven\apache-maven-3.9.15


## structure
1. 기본 모듈은 내부 플러그인
2. 외부 모듈(그룹웨어가 아닌 타 시스템의 경우)는 외부 플러그인
  - api를 제공하여 구현하여 jar로 제공받아 수집기에 플러그인으로 셋팅할 수 있게 한다.
3. 프로젝트 구성은 기능 별로 모듈을 나눈다.

## 가능성
1. 앞으로 계속 확장해 나갈 예정이므로 감안하여 개발