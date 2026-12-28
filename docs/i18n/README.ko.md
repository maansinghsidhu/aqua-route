# AquaRoute — 풀 LSI 계산기 &amp; 서비스 경로 콘솔

**AquaRoute** (`com.northfield.aquaroute`)는 풀 서비스 기술자 및 1인 경로 운영자를 위해 제작된 오프라인 우선 안드로이드 현장 콘솔입니다. 강제 로그인이나 클라우드 종속성 없이, 정확한 랭겔리어 포화지수(LSI) 균형 계산, 표면 맞춤형 약품 투여량 산출, 통신 음영 지역에서의 정지 확인, 집주인 서비스 요약 및 브랜드 PDF 도어 행거 공유를 제공합니다.

## 주요 기능
- **실시간 반원형 LSI 게이지 콘솔:** pH, 수온, 칼슘 경도, 총 알칼리도, CYA, TDS/염분을 조절함에 따라 부식성에서 적정 균형, 스케일 형성으로 부드럽게 전환되는 `-0.50` ~ `+0.50` 랭겔리어 포화지수 균형 아크.
- **정확한 약품 투여 처방 엔진:** 직사각형, 타원형, 강낭콩형, 자유형 풀 용적 및 플라스터, 비닐, 파이버글라스 표면에 맞추어 액체 염소(12.5%), 염산(31.45%), 베이킹소다, 염화칼슘, CYA 안정제의 정확한 `fl oz`, `oz`, `lbs`(또는 미터법 `mL`/`g`) 조정량 계산.
- **가로형 경로 정지 카루셀:** 출입문 코드, 필터 PSI 로그, 바구니/브러시/진공 체크리스트가 포함된 오늘의 풀 정지를 스와이프하고 집주인 문자(SMS) 요약을 즉시 공유.
- **Jetpack Glance 홈 화면 위젯 &amp; 알림 창 퀵 액션:** 홈 화면에서 남은 정지와 다음 출입문 코드를 확인하거나 알림 창에서 직접 정지를 완료로 표시.
- **AquaRoute Pro (`Google Play Billing v8`):** 작업 전후 사진 선택기가 포함된 브랜드 PDF 도어 행거 보고서, Gemini 2.5 Flash 시험지 및 염소 발생기 진단, 12개월 LSI 트렌드 차트, 약품 비용 분석, 선택적 테넌트 격리 Cloud Firestore 백업 잠금 해제.

## 빌드 &amp; 검증
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## 개인정보 처리방침 &amp; 지원
- **개발사:** Northfield Software LTD (영국 버밍엄)
- **지원 문의:** `support@northfieldsoftware.co.uk`
- **개인정보 처리방침:** [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)
