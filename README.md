# 특파원 (Correspondent)

오늘 날씨에 맞는 옷차림을 캐릭터가 알려주는 안드로이드 앱입니다.
단순히 "몇 도"가 아니라 습도·바람·일교차까지 반영한 **체감 기준**으로 추천합니다.

출퇴근·등하교처럼 시간대에 따라 있는 장소가 다른 사용자를 위해,
집과 회사(학교) 두 지역의 날씨를 함께 비교해 주는 출퇴근 모드를 제공합니다.

## 주요 기능

- **체감 기반 옷차림 추천** — 기온에 습도·바람·일교차를 종합한 체감온도(Apparent Temperature)와 불쾌지수(THI)를 계산해, 같은 24°라도 습한 날·바람 부는 날을 다르게 안내합니다.
- **캐릭터 안내** — 남/여 캐릭터가 말풍선으로 오늘의 날씨와 옷차림을 대화체로 알려줍니다.
- **시간별 날씨** — 현재부터 12시간의 시간별 예보를 체감 기준으로 보여줍니다.
- **지역 즐겨찾기 / 빠른 전환** — 자주 보는 지역을 저장하고, 홈 상단 칩으로 즉시 전환합니다.
- **출퇴근 모드** — 집·회사 두 지역을 등록하면 날씨를 한눈에 비교하고, 현재 시각에 맞는 지역을 강조합니다. 출근/퇴근 시각을 15분 단위로 설정할 수 있으며, 주말에는 유지 여부를 물어봅니다. (즐겨찾기 2곳 이상일 때 사용 가능)
- **온도 민감도 설정** — 추위/더위 민감도에 따라 추천 기준을 보정합니다.
- **공지사항** — 앱 내 업데이트 소식을 확인합니다.

## 기술 스택

- **언어**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **아키텍처**: MVVM + Clean Architecture
- **DI**: Hilt
- **네트워크**: Retrofit + OkHttp
- **로컬 저장**: DataStore (Preferences)
- **비동기**: Coroutines / Flow
- **화면 이동**: Navigation Compose
- **직렬화**: kotlinx.serialization
- **광고**: Google AdMob

## 아키텍처

의존 방향은 **presentation → domain ← data** 를 따릅니다. 도메인은 어떤 계층에도 의존하지 않고, 프레젠테이션과 데이터가 각각 도메인을 바라봅니다.

| 계층 | 역할 |
|------|------|
| `presentation` | Compose 화면, ViewModel, 네비게이션, 테마, UI 모델·매퍼 |
| `domain` | 도메인 모델, Repository 인터페이스, UseCase, 체감 계산 등 순수 로직 |
| `data` | Repository 구현, 원격 API, DTO, DataStore, 매퍼 |
| `di` | Hilt 모듈 |
| `core` | 공용 유틸 |

## 프로젝트 구조

```
com.jsworld.android.correspondent
├─ presentation      # 화면 · ViewModel · 네비게이션 · 테마 · UI 모델/매퍼
├─ domain            # 도메인 모델 · Repository 인터페이스 · UseCase · 체감 계산
├─ data              # Repository 구현 · API · DTO · DataStore · 매퍼
├─ di                # Hilt 모듈
└─ core              # 공용 유틸
```

## 빌드 방법

### 요구 사항

- Android Studio (최신 안정 버전)
- JDK 11
- Android SDK (compileSdk 36 / minSdk 28)

### local.properties 설정

API 키는 저장소에 포함되지 않습니다. 프로젝트 루트에 `local.properties` 파일을 만들고 아래 값을 채워주세요.

```properties
sdk.dir=/Users/<사용자>/Library/Android/sdk
KMA_SERVICE_KEY=발급받은_기상청_서비스키
```

`KMA_SERVICE_KEY`는 [공공데이터포털](https://www.data.go.kr)에서 기상청 단기예보 API를 신청해 발급받을 수 있습니다.

### 빌드 · 실행

```bash
./gradlew assembleDebug     # 디버그 APK 빌드
```

Android Studio에서 열어 실행하거나, 위 명령으로 APK를 생성할 수 있습니다.

## 데이터 출처

- 기상청(KMA) 단기예보 API — 현재 날씨 및 시간별 예보

## 라이선스

별도 명시가 없으면 개인 프로젝트로 관리됩니다.
