
# 전세안전 (Jeonse Safe)

공공데이터 기반 전세 계약 위험도 진단 및 정보 제공 웹 서비스

## 1. 프로젝트 소개

전세 계약 과정에서 임차인이 확인해야 하는 부동산 정보는 여러 기관에 분산되어 있으며, 전문적인 부동산 지식이 부족한 사용자는 보증금 회수 위험성을 판단하기 어렵습니다.

전세안전은 매매·전월세 실거래가, 건축물대장, 공동주택 공시가격 등의 공공데이터와 사용자가 입력한 계약정보를 활용하여 전세 계약의 위험 요소를 분석하고, 계약 단계별 확인 사항을 제공하는 서비스입니다.

### 개발 목적

- 전세 계약 관련 정보 접근성 개선
- 공공데이터 기반 전세 위험도 판단 지원
- 계약 단계별 필수 확인 사항 제공
- 지역별 부동산 시세 및 거래 추이 제공
- 전세 계약 관련 정보와 경험 공유

## 2. 프로젝트 개요

| 구분 | 내용 |
| --- | --- |
| 프로젝트명 | 전세안전 (Jeonse Safe) |
| 개발 형태 | 개인 풀스택 웹 프로젝트 |
| 서비스 형태 | 공공데이터 기반 전세 안전 진단 서비스 |
| Backend | Spring Boot, Java |
| Frontend | React, TypeScript |
| Database | MySQL |
| 개발 환경 | Eclipse(STS), Visual Studio Code |
| 버전 관리 | Git, GitHub |

## 3. 기술 스택

### Backend

- Java 17
- Spring Boot
- Spring Security
- JWT
- MyBatis
- Gradle
- Lombok

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS
- daisyUI
- Axios
- React Router
- Kakao Maps JavaScript API

### Database

- MySQL 8.0
- InnoDB
- UTF-8 (utf8mb4)

### Tools

- Eclipse / STS
- Visual Studio Code
- MySQL
- Git / GitHub
- ERwin Data Modeler

## 4. 주요 기능

### 전세 안전 진단

- 도로명주소 검색 및 건축물 정보 조회
- 건축물 동·호수 및 전용면적 확인
- 매매 실거래가 기반 주택 가격 추정
- 전세가율 및 채무 관련 위험 분석
- 주변 전세보증금 비교
- 공동주택 공시가격 및 건축물 정보 분석
- 종합 위험등급과 항목별 판단 근거 제공
- 회원별 진단 결과 저장 및 이력 조회

### 계약 체크리스트

- 계약 전, 계약 당일, 입주 시, 계약 후 확인 사항 제공
- 총 24개 기본 체크리스트 항목
- 필수·선택·조건부 필수 항목 구분
- 단계별 진행률 확인
- 비회원 체크 상태 브라우저 저장
- 로그인 시 비회원 체크리스트와 회원 데이터 병합

### 지역별 시세

- 시·도, 시·군·구, 법정동별 조회
- 주택 유형 및 조회 기간 선택
- 월별 매매·전세 실거래가 통계 제공
- 전세가율 변화 시각화
- 카카오맵 기반 지역 위치 확인

### 커뮤니티

- 카테고리별 게시글 조회
- 게시글 등록, 수정, 삭제
- 검색 및 페이지네이션
- 댓글 및 대댓글
- 게시글 좋아요
- 본인 작성 게시글 및 댓글 조회

### 회원 관리

- 회원가입 및 로그인
- JWT 기반 인증
- 회원정보 조회 및 수정
- 비밀번호 변경 및 회원 탈퇴
- 저장된 진단 이력과 체크리스트 관리

### 관리자 기능

- 관리자 대시보드
- 회원 조회 및 관리
- 게시글 및 댓글 관리
- 체크리스트 항목 등록·수정 및 활성 상태 관리
- 공공데이터 수집 현황 확인
- 배치 작업 이력 조회 및 실패 작업 재시도

## 5. 시스템 아키텍처

```mermaid
flowchart LR
    U[사용자] --> F[React / TypeScript]
    F <-->|REST API| B[Spring Boot]
    B --> S[Spring Security / JWT]
    B --> M[MyBatis]
    M --> D[(MySQL)]
    B <-->|공공데이터 조회| A[외부 공공 API]
    T[배치 스케줄러] --> B
    F --> K[Kakao Maps API]
```

React 기반 프론트엔드와 Spring Boot 기반 백엔드를 분리하고, REST API를 통해 데이터를 교환하도록 구성하였습니다.

## 6. 전세 안전 진단 흐름

```mermaid
flowchart TD
    A[주소 검색] --> B[건축물 정보 및 동·호수 확인]
    B --> C[전용면적 및 계약정보 입력]
    C --> D[공공데이터 조회 및 매칭]
    D --> E[주택 가격 추정]
    E --> F[항목별 위험도 분석]
    F --> G[종합 위험등급 산정]
    G --> H[진단 결과 및 권장사항 제공]
    H --> I[회원 진단 결과 저장]
```

### 진단 설계 특징

- 유사 주택의 실거래가를 활용한 주택 가격 추정
- 데이터 수집 여부 및 표본 수를 고려한 추정 신뢰도 관리
- 미확인 정보를 별도로 구분하여 평가
- 종합점수와 항목별 판단 근거를 함께 제공
- 진단 규칙 버전 및 결과 정보 저장

## 7. 데이터베이스

총 16개 테이블로 구성하였습니다.

| 구분 | 테이블 |
| --- | --- |
| 회원 | member |
| 진단 | diagnosis, diagnosis_item |
| 체크리스트 | checklist_item, member_checklist |
| 커뮤니티 | board, board_comment, board_like |
| 건축물 캐시 | building_cache, building_unit_cache |
| 공시가격 | official_price |
| 부동산 거래 | sale_trade, rent_trade |
| 지역 정보 | legal_dong_code, region_stats |
| 배치 관리 | batch_job_log |

### 초기 데이터

- 기본 체크리스트: 24건
- 법정동코드: 53,403건
- 활성 법정동코드: 20,560건

### 데이터베이스 설계 특징

- 기본키 및 외래키를 통한 데이터 관계 관리
- UNIQUE 제약조건을 활용한 중복 데이터 방지
- 주요 검색 조건에 대한 인덱스 구성
- 회원별 진단 결과 및 체크리스트 데이터 분리
- 소프트 삭제 방식 적용
- 수집 데이터와 분석 결과의 분리 저장

## 8. 외부 API 활용

| 제공기관 | 활용 데이터 |
| --- | --- |
| 행정안전부 | 도로명주소 검색 |
| 국토교통부 | 아파트 매매 실거래가 |
| 국토교통부 | 아파트 전월세 실거래가 |
| 국토교통부 | 연립·다세대 매매 실거래가 |
| 국토교통부 | 연립·다세대 전월세 실거래가 |
| 국토교통부 | 건축물대장 정보 |
| V-World | 공동주택 공시가격 |
| 행정표준코드관리시스템 | 법정동코드 |
| Kakao Maps | 지역 위치 지도 표시 |

## 9. 기술적 설계 및 개선 사항

### 외부 API 호출 관리

건축물 정보와 공시가격은 캐시 테이블을 활용하여 동일한 정보에 대한 반복 조회를 줄일 수 있도록 설계하였습니다.

캐시 수집 시각을 관리하고, 필요한 경우 외부 API를 통해 데이터를 갱신합니다.

### 배치 기반 데이터 수집

실거래가 데이터는 지역 및 대상 연월을 기준으로 수집합니다.

배치 작업의 실행 상태, 수집 건수, 저장 건수, 실패 건수 및 오류 정보를 기록하며, 관리자가 실패 작업을 확인하고 재시도할 수 있도록 구성하였습니다.

### 예외 처리

공통 API 응답 구조와 예외 처리 체계를 구성하여 프론트엔드와 백엔드 간 오류 처리 방식의 일관성을 확보하였습니다.

### 데이터 정합성

- 법정동코드 기반 지역 정보 매칭
- 건축물 및 실거래가 정보 정규화
- 유효하지 않은 입력값 검증
- 사용자별 데이터 접근 권한 확인
- 중복 저장 방지를 위한 제약조건 활용

## 10. 보안 설계

- Spring Security 기반 인증 및 접근 권한 제어
- JWT 기반 무상태 인증
- 일반 회원과 관리자 권한 분리
- 비밀번호 해시 저장
- 로그인 사용자 및 데이터 소유권 확인
- 진단 결과 저장 시 서버 측 결과 검증
- 입력값 유효성 검사
- API 인증키 및 DB 비밀번호 환경변수 분리
- .gitignore를 활용한 민감 설정 파일 제외

실제 운영 환경으로 배포하기 전 추가적인 보안 점검 및 테스트용 API 제한이 필요합니다.

## 11. 프로젝트 구조

```text
jeonse_safe/
├── backend/
│   └── JeonseProject/
│       ├── src/main/java/
│       ├── src/main/resources/
│       ├── gradle/
│       ├── build.gradle
│       └── settings.gradle
├── frontend/
│   └── my-jeonse/
│       ├── src/
│       ├── public/
│       ├── package.json
│       └── .env.example
├── database/
│   ├── 01_schema.sql
│   ├── 02_seed_checklist.sql
│   └── 03_seed_legal_dong.sql
├── .gitignore
└── README.md
```

## 12. 실행 방법

### 사전 준비

- JDK 17
- MySQL 8.0
- Node.js 및 npm
- 외부 공공데이터 API 인증키
- 카카오맵 JavaScript 키

### 데이터베이스 설정

새로운 MySQL 환경에 다음 SQL 파일을 순서대로 실행합니다.

1. database/01_schema.sql
2. database/02_seed_checklist.sql
3. database/03_seed_legal_dong.sql

실거래가 및 지역별 시세 데이터는 별도의 데이터 수집 및 집계 작업이 필요합니다.

### 백엔드 환경변수 설정

| 환경변수 | 용도 |
| --- | --- |
| DB_USERNAME | MySQL 사용자명 |
| DB_PASSWORD | MySQL 비밀번호 |
| JUSO_API_KEY | 도로명주소 API |
| APT_SALE_API_KEY | 아파트 매매 API |
| APT_RENT_API_KEY | 아파트 전월세 API |
| RH_SALE_API_KEY | 연립·다세대 매매 API |
| RH_RENT_API_KEY | 연립·다세대 전월세 API |
| BUILDING_API_KEY | 건축물대장 API |
| VWORLD_API_KEY | 공동주택 공시가격 API |
| JWT_SECRET | JWT 서명 비밀키 |

### 백엔드 실행 (Windows)

```powershell
cd backend/JeonseProject
.\gradlew.bat bootRun
```

백엔드 주소: http://localhost:8080

### 프론트엔드 실행

```powershell
cd frontend/my-jeonse
npm ci
```

.env.example을 참고하여 .env.local 파일을 생성하고 카카오 JavaScript 키를 설정합니다.

```env
VITE_KAKAO_MAP_KEY=YOUR_JAVASCRIPT_KEY
```

```powershell
npm run dev
```

프론트엔드 기본 개발 주소: http://localhost:5173

## 13. 데이터 출처

- 공공데이터포털: https://www.data.go.kr/
- 도로명주소 안내시스템: https://www.juso.go.kr/
- 행정표준코드관리시스템: https://www.code.go.kr/
- V-World: https://www.vworld.kr/
- Kakao Maps API: https://apis.map.kakao.com/

법정동코드 초기 데이터는 행정안전부에서 제공하는 법정동코드 자료를 기반으로 DB 적재용 SQL 변환, 지역 계층 분류 및 수집 대상 설정을 수행한 것입니다.

외부 데이터의 이용은 각 제공기관의 이용조건을 따릅니다.

## 14. 한계점 및 향후 개선 방향

- 공공데이터의 수집 범위 및 제공 시점에 따른 분석 한계
- 실거래가 부족 지역의 가격 추정 정확도 개선
- 등기사항증명서 및 권리관계 정보 연계 확대
- 분석 규칙 및 위험도 가중치 검증
- 데이터 수집 대상 지역 확대
- 운영 환경 보안 및 성능 최적화
- 자동화 테스트 확대

## 15. 이용 안내

본 서비스는 공공데이터 및 사용자 입력정보를 기반으로
전세 계약의 위험 요소를 참고할 수 있도록 개발되었습니다.

진단 결과는 실제 전세보증금 반환이나 계약의 안전성을
보장하지 않으며, 계약 전 관련 증빙서류 및 권리관계를
별도로 확인해야 합니다.
