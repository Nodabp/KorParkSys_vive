# 기존 화면 캡처용 실행 환경

리메이크 전 JSP 앱을 로컬에서 실행하고 포트폴리오 비교 화면을 보존한다.
기존 Java/JSP/CSS/JS/SQL 파일은 변경하지 않는다.

## 실행

프로젝트 루트에서 Docker Desktop을 실행한 상태로 다음 명령을 사용한다.

```powershell
docker compose -f tools/baseline/compose.yaml up -d --build
```

- 주소: http://localhost:18080/login.do
- 로컬 시연 계정: `admin@example.test` / `baseline-demo-only`
- 종료: `docker compose -f tools/baseline/compose.yaml down`
- 이 환경은 실제 운영용이 아니며 웹 포트는 루프백에만 공개한다. DB 포트는 호스트에 공개하지 않는다.

## 원본과의 차이

- Docker 빌드 안에서만 로컬 DB 연결용 `setting.properties`를 생성한다.
- 원본 스키마와 샘플 데이터를 그대로 적용한 다음 `demo-data.sql`을 실행한다.
- 시연용 로그인 비밀번호, 현재 날짜 기준 샘플 입출차·정기권 기간, 활성 주차 기록과 일치하는 자리 점유 상태만 보정한다.
- 원본 화면과 비즈니스 로직은 유지한다. 원본 오류가 발견되면 별도로 기록한다.
- 원본 테스트는 DB를 직접 변경할 수 있으므로 캡처 환경 구축에서는 실행하지 않는다. `gradle war`로 패키징한다.

## 원본 보존

- 출처: https://github.com/Nodabp/koreaitParkingSystem/tree/main
- 다운로드 날짜: 2026-12-07 (Asia/Seoul)
- 원본 ZIP: `portfolio/before/original-main.zip`
- SHA-256: `7459338E87CEAFB3F37A5B55E1E2B84E364E37AAB8FAED6CAA8A9E1963FECC35`
- 원본 Git 이력은 가져오지 않았다. 개인 리메이크 게시 시에는 별도 새 Git 이력을 시작한다.
- 원본 ZIP은 로컬 보관용이며 GitHub 업로드 대상에서 제외한다.

## 캡처 기준

대표 화면은 대시보드이며 입차, 출차 조회, 할인, 정기권, 요금 설정도 함께 보존한다.
캡처 시 사용한 화면 크기와 데이터를 기록하여 리메이크 후 같은 기준으로 비교한다.

2026-12-07에 로그인·대시보드·입차·출차 조회·할인·회원 목록·요금 설정·차량 검색 8장을
`portfolio/before`에 JPEG로 저장했다. 기본 브라우저 뷰포트는 781 × 891 CSS px,
배율은 1이며 기본적으로 페이지 전체를 캡처했다. 로그인과 차량 검색은 캡처 도구의
전체 페이지 렌더링 문제를 피하기 위해 뷰포트 캡처를 사용했다.
세부 정보는 `capture-info.json`에 기록했다.
입차 화면의 입력값은 제출하지 않았고, 출차도 확정하지 않았다.

실행 확인 중 원본 로그인 폼은 이메일만 허용하지만 원본 샘플 계정은 `admin1`인 불일치가
확인돼 시연 DB에서만 `admin@example.test`로 변경했다.
원본 ZIP과 현재 파일의 SHA-256을 비교하여 원본 119개 파일이 모두 동일함을 확인했다.
빌드와 화면 조회·요금 미리보기까지 확인했으며 입출차 저장과 전체 테스트의 통과를 의미하지 않는다.
