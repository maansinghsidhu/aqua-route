# 개인정보 처리방침 — AquaRoute

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD  
**주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** support@northfieldsoftware.co.uk  
**전화번호:** +447821354276  

## 1. 오프라인 우선 아키텍처
AquaRoute는 100% 오프라인으로 작동하도록 설계되었습니다. 풀 정지, 출입문 코드, 수질 측정값, 약품 투여 로그, 서비스 체크리스트는 Android Room 및 DataStore를 사용하여 기기에 로컬로 저장됩니다. 핵심 LSI 계산기, 경로 체크리스트, SMS 요약 툴을 사용하기 위해 계정을 만들거나 로그인할 필요가 전혀 없습니다.

## 2. 민감한 권한 없음 및 사진 선택기
AquaRoute는 카메라, 위치, 연락처 또는 광범위한 저장소 권한을 요청하지 않습니다. 도어 행거 PDF에 작업 전후 풀 사진을 첨부하거나 AI 진단으로 시험지 및 장비 패드 사진을 분석할 때, AquaRoute는 권한이 필요 없는 안드로이드 시스템 사진 선택기를 사용하여 앱이 사용자가 선택한 특정 이미지에만 접근하도록 합니다.

## 3. 선택적 클라우드 동기화 및 AI 진단 (Pro)
- **선택적 Google 로그인 및 Firestore 동기화:** 설정에서 Google Credential Manager를 통해 로그인하기로 선택한 경우, 경로 정지, 수질 로그, 템플릿 및 설정이 인증된 사용자 ID로 엄격하게 범위가 지정된 테넌트 격리 Cloud Firestore 데이터베이스(`aqua-route`)에 동기화됩니다(`/users/{uid}/...`). 언제든지 로그아웃할 수 있습니다.
- **AI 시험지 및 장비 패드 진단:** 온라인에서 AI 진단을 실행하면, 선택한 이미지와 증상 텍스트가 수질 측정값 및 조치 단계를 생성하는 목적으로만 Firebase AI Logic(`gemini-2.5-flash`)을 통해 전송됩니다. 광고 식별자나 행동 추적 SDK는 포함되지 않습니다.

## 4. Google Play Billing
인앱 구독 및 평생 소장판(`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`)은 Google Play Billing을 통해 안전하게 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 5. 데이터 내보내기, 삭제 및 문의
언제든지 전체 경로 및 수질 로그를 CSV 또는 JSON으로 내보내거나 앱에서 개별 풀 정지를 삭제할 수 있습니다. 데이터 삭제 요청이나 개인정보 관련 문의는 **support@northfieldsoftware.co.uk**으로 이메일을 보내주세요.
