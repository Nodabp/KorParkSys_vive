# 원본 프로젝트 이력 간단 확인

확인일: 2026-12-07 (Asia/Seoul)

## 출처와 확인 범위

- 저장소: [Nodabp/koreaitParkingSystem](https://github.com/Nodabp/koreaitParkingSystem)
- 기준: `main`의 HEAD [`256bbf5`](https://github.com/Nodabp/koreaitParkingSystem/commit/256bbf5f01c4fad08e8e1e1042f29b5b66980c73)
- GitHub API로 위 커밋에서 도달 가능한 커밋 110개를 두 페이지에 걸쳐 확인했다. 브랜치에만 남은 커밋은 집계하지 않았다.
- 작성자·날짜·제목·부모 커밋·브랜치 HEAD는 [original-history.json](./original-history.json)에 보관했다. 이메일과 코드 패치는 저장하지 않았다.
- 원본 `.git`은 다운로드하지 않았다. 이력 조사 당시에는 새 Git 저장소도 없었으며, 이후 개인 리메이크 게시용으로 별도의 새 이력을 시작한다.

## 사용자가 설명한 배경

- 교육 과정의 4인 팀 프로젝트였다.
- 사용자가 팀장으로 MVC 패턴을 팀원에게 설명하고 실습시키기 위한 교보재 성격으로 만들었다.
- 사용자가 주요 구현과 커밋을 주도했다.

팀 규모와 교육 의도는 사용자 설명이다. 아래 이력은 주요 구현·통합을 주도했다는 설명을 뒷받침하지만, 교육 활동 자체를 입증하는 기록은 아니다.

## 이력에서 확인한 사실

GitHub가 연결해 준 작성자 계정을 기준으로 묶었다. `Nodabp`에는 `LBMDT`, `byeongmin`, `LeeByeongMin`, `Nodabp`라는 작성자명이 연결돼 있다.

| 작성자 계정 또는 이름 | 전체 커밋 | 병합 제외 커밋 |
|---|---:|---:|
| Nodabp (사용자) | 69 | 53 |
| gudrhs8304 | 21 | 18 |
| kimmingyeong (계정 연결 없음) | 14 | 12 |
| kehe12 | 5 | 5 |
| Repository security cleanup (후속 정리) | 1 | 1 |
| 합계 | 110 | 89 |

- 사용자의 커밋은 전체의 약 62.7%로 가장 많다. 병합 제외 기준은 53/89개, 약 59.6%다.
- 2025년 6~7월 작성일 기준 개발기 커밋은 104개이며, 사용자 커밋은 64개다.
- 전체 21개 병합 커밋 중 사용자가 작성한 병합은 16개다. 팀원 작업을 통합한 흐름이 반복해서 보인다.
- 확인한 브랜치는 `main`, `lbm`, `middle`, `kdh`, `kdh2`, `khg`, `khg-2`, `kmg`, `kmg2`다. 브랜치명만으로 개인별 역할을 단정하지 않는다.

## 대표 변경 흐름

아래 날짜는 커밋 작성 시각을 한국 시간으로 환산했다. 일부 커밋은 제목뿐 아니라 변경 파일 목록도 확인했다.

| 날짜 (KST) | 커밋 | 확인 내용 |
|---|---|---|
| 2025-06-23 | [`2c605b2`](https://github.com/Nodabp/koreaitParkingSystem/commit/2c605b2bf257cae1798bcfcaae2cf91f5b0f9027) | 사용자 작성 최초 커밋, `lbm work` |
| 2025-06-25 | [`308fc99`](https://github.com/Nodabp/koreaitParkingSystem/commit/308fc99a6ada9b391456d5ede6a47b37fc20c6c6) | 사용자 작성 `setup ver1`: 공통 화면·사이드바·상단바·스타일·대시보드 관련 파일 추가/수정 |
| 2025-06-27 | [`c58f7df`](https://github.com/Nodabp/koreaitParkingSystem/commit/c58f7df595c07061d82af5fbfad3edf019fd6469) | 사용자 작성 `멤버 페이지 구현`: 회원·로그인 화면과 공통 레이아웃 수정 |
| 2025-06-29 | [`bd9d395`](https://github.com/Nodabp/koreaitParkingSystem/commit/bd9d395e6c8597a83f74e0297b1a1822f748d391) | 사용자 작성 `dao complete`: 관리자 DAO 추가, 주차 기록·자리·요금·회원 DAO 수정, SQL 파일 이동 |
| 2025-06-30 | [`90325a2`](https://github.com/Nodabp/koreaitParkingSystem/commit/90325a2890f2c39e8bc62bfbed192ccc6e966158) | 사용자 작성 `controller submit`: 대시보드·입차·로그인 컨트롤러와 관리자·차량·입차 서비스 추가, JSP 경로 정리 |
| 2025-07-02 | [`56b4a7c`](https://github.com/Nodabp/koreaitParkingSystem/commit/56b4a7c7f978974dc6e0c76f4d999c03d3cde648) | 사용자 작성 `kdh → middle` 병합. 커밋 메시지에 컨트롤러·DAO·서비스·테스트의 충돌 파일이 기록됨 |
| 2025-07-09 | [`b535476`](https://github.com/Nodabp/koreaitParkingSystem/commit/b535476747e11f96b3c9f7a06ede6e8458ab85e2) | 사용자 작성 `kdh → middle` 병합과 충돌 파일 기록 |
| 2025-07-11 | [`c760ede`](https://github.com/Nodabp/koreaitParkingSystem/commit/c760ede21d348af3f99302431a45d0f828d2b6cf) | 사용자 작성 검색 버그 수정: 검색 컨트롤러와 검색 JSP 수정 |
| 2026-11-28 | [`256bbf5`](https://github.com/Nodabp/koreaitParkingSystem/commit/256bbf5f01c4fad08e8e1e1042f29b5b66980c73) | 사용자 작성 공개 소스·실행 안내 문서 정리 |

## 해석과 한계

초기 화면 구성, 데이터 접근 계층, 컨트롤러·서비스 구현, 팀원 브랜치 병합, 후속 버그 수정에 사용자 작성 커밋이 확인된다. 따라서 **주요 구현과 통합을 주도한 팀장**이라는 표현에 근거가 있다.

다만 커밋 수는 코드 작성량이나 기능 기여율이 아니다. 현재 이력에는 같은 제목·작성 시각을 가진 서로 다른 SHA도 있으며, README에 2026-11-28 보안 정리와 이력 재작성 사실이 명시돼 있다. 원래 개발 당시의 통계와 동일하다고 단정하지 않는다. 스타일 템플릿 추가·삭제도 있어 변경 줄 수로 개인 기여율을 계산하지 않았다.

개별 커밋의 작성자는 확인했지만 병합된 코드 전체의 최초 작성자나 팀원의 실제 작업량을 모두 추적한 것은 아니다. **“혼자 전부 구현” 또는 “코드 기여도 63%”로 표현하지 않는다.**

## 포트폴리오용 문장 초안

> 교육 과정의 4인 팀 프로젝트에서 팀장을 맡아, 팀원들이 MVC 패턴을 이해하고 실습할 수 있도록 주차관리 시스템의 구조와 주요 기능을 구현했다. 팀원 작업의 통합과 후속 수정을 주도했으며, 이후 동일한 핵심 기능을 바이브 코딩으로 리메이크해 개발 과정과 사용성을 비교했다.

이 문장은 이력 조사 후 개인 리메이크 구현·검증을 완료한 상태를 반영한다. 상세 결과는 [리메이크 검증 기록](./after/verification.md)을 참고한다.
