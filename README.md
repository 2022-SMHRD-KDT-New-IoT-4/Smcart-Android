# SMCart Android

2023년 스마트 카트 Android 팀 프로젝트의 유지보수 버전입니다. 기존 화면·리소스를 유지하면서 빌드 도구,
장바구니 상태, QR 이동, 비동기 통신과 데모 결제 표시를 정리했습니다.

## 실행 환경

- JDK 17 또는 21
- Gradle Wrapper 9.9.3, Android Gradle Plugin 9.5.3(내장 Kotlin)
- Android SDK Platform 37, Build Tools 36.0.0
- 최소 Android 6.0 API 23, 대상 API 35

Android Studio에서 이 폴더를 열고 SDK 경로를 설정합니다. local.properties는 각 PC에서만 생성하고 커밋하지 않습니다.

```sh
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

Windows에서는 `gradlew.bat`를 사용합니다. 기본 debug 빌드는 **SMCart 데모**입니다.
런처는 Splash → Login이며 데모 로그인에는 비어 있지 않은 임의 값을 입력합니다.
실제 계정 생성·서버 QR 연결·금전 청구는 수행하지 않습니다.

## 실제 연동 설정

이 저장소에는 운영 백엔드와 실제 결제 승인 API가 없습니다. 예전 실습 서버 IP는 재사용하지 않습니다.
실제 연동은 운영자가 소유·관리하는 HTTPS 서버와 API 계약을 확인한 뒤 설정해야 합니다.

```sh
./gradlew :app:assembleDebug -Psmcart.demo=false -Psmcart.apiBaseUrl=https://YOUR_SERVER/cart
```

release 빌드는 항상 데모를 끕니다. URL을 지정하지 않으면 네트워크 요청 없이 설정 필요 안내를 표시합니다.
평문 HTTP는 허용하지 않습니다. 기존 경로 AndLogin.do, AndJoin.do, Qr.do, Barcode2.do의 연결 지점은 유지했지만
현재 서버에서 인증·가입·세션·상품 응답 계약을 검증한 것은 아닙니다.

Barcode2.do의 prod_price는 단가, prod_cnt는 1~999 정수로 처리합니다. 서버 계약이 다르면 맞춰야 합니다.
실제 모드의 장바구니 수량·삭제와 결제는 대응 서버 API가 없어 활성화하지 않았습니다.
임의의 응답만으로 안전한 서버 인증을 보장할 수 없으며 운영 적용 전 인증 프로토콜을 별도 검토해야 합니다.

## 수정한 주요 문제

- Gradle 7.5와 JDK 21의 빌드 실패를 Gradle 9.9.3·AGP 9.5.3 및 최신 AndroidX 의존성으로 수정했습니다. Glide 5.x는 Kotlin stdlib 2.4 충돌로 보류(4.16.0 유지)했습니다.
- 장바구니 수량을 TextView에만 쓰던 코드를 모델 갱신으로 바꿨습니다.
- 단가·수량으로 Long 합계를 계산하고 비동기 응답 후 목록과 합계를 갱신합니다.
- 로컬 시연 장바구니와 마지막 영수증은 재생성·재시작 후에도 유지합니다.
- 정수로 변환할 수 없는 상품 이미지 문자열을 안전한 drawable·HTTPS 로딩으로 처리합니다.
- QR 화면의 4초 강제 이동을 제거하고 결과 확인 후에만 이동합니다.
- Activity 전역 lateinit 큐·결과와 불필요한 HandlerThread를 제거했습니다.
- 화면 종료 시 요청과 예약 콜백을 취소합니다.
- 내부 Activity의 외부 실행을 막고 결제 이력 화면을 Manifest에 등록했습니다.
- 임의로 만들던 결제 성공·금액·구매 이력은 실제 데이터처럼 표시하지 않습니다.

## 테스트

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

계측 검사는 **기본 debug 데모 모드**와 연결된 에뮬레이터/단말에서 수행합니다.
수량 경계·합계·잘못된 응답, RecyclerView 재바인딩, Activity 재생성, 삭제 합계, 영수증,
빈 장바구니, QR 자동 이동 방지, 로그인부터 장바구니까지의 흐름을 검사합니다.
최종 실행 결과와 남은 제약은 docs/유지보수점검.md와 evidence에 기록합니다.
최종 로컬 결과는 단위 12개·Android 계측 10개 통과, Lint 오류 0개·경고 258개입니다.

## 모듈과 범위

실제 빌드 대상은 settings.gradle에 포함된 app 하나입니다.
app2, appcopy, copyy는 과거 복사본으로 보존했으며 현대화·검증 범위에 포함하지 않습니다.
직접 DB 접근용 MariaDB 드라이버, 미사용 Vision·Jsoup 의존성은 활성 app에서 제거했습니다.
과거 팀 프로젝트 전체를 특정 개인의 단독 개발 성과로 표시하지 않습니다.

## 미확인 항목

운영 서버, 실물 QR/카트 모듈, 카메라 권한 거부·실제 스캔 품질, 실결제,
여러 제조사 실제 단말, Play Store 배포와 릴리스 서명은 별도 검증이 필요합니다.

## 문서

- [요구사항 분석서](docs/01_요구사항분석서.md)
- [요구사항 명세서](docs/02_요구사항명세서.md)
- [포트폴리오](docs/03_포트폴리오.md)
- [순서도](docs/04_순서도.md)
- [데이터 정의서](docs/05_데이터정의서.md)
- [유지보수 점검](docs/유지보수점검.md)
