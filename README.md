<div align="center">

# ≡ OnePlus No Splashscreen

### TMAP, NAVER Map, Baemin 시작 화면을 조용히 줄이는 LSPosed 모듈

**한국어** | [English](README.en.md) | [日本語](README.ja.md)

</div>

이 모듈은 특정 앱의 시작 화면, 전체 화면 광고, 시작 이미지 같은 방해 요소를 최대한 짧게 줄입니다.

완전히 없애는 프로젝트는 아닙니다. Android의 starting window는 앱 코드보다 먼저 뜰 수 있어서, LSPosed 앱 hook만으로는 100% 제거할 수 없습니다. 이 프로젝트는 그 다음 단계에서 보이는 화면을 최대한 빨리 숨기는 쪽입니다.

## 기능

- TMAP `com.skt.tmap.ku`: `TmapIntroActivity`의 시작 흐름을 건너뜁니다.
- NAVER Map `com.nhn.android.nmap`: Google ad activity를 닫고, 큰 시작 이미지와 배경을 숨깁니다.
- NAVER Map: 시작할 때 길찾기 화면으로 잘못 들어가지 않도록 기본 진입점을 유지합니다.
- NAVER Map: 앱이 자동 회전을 다시 켜려고 할 때 세로 고정을 유지합니다.
- Baemin 분석 APK `com.sampleapp`: `StoryAdFullScreenActivity`를 닫습니다.

## 호환

- Android 8.0 이상
- LSPosed 또는 호환 Xposed 환경
- scope에 등록된 앱:
  - `com.skt.tmap.ku`
  - `com.nhn.android.nmap`
  - `com.sampleapp`

**주의:** 앱 내부 클래스 이름을 직접 hook합니다. 앱 업데이트로 클래스나 메서드가 바뀌면 일부 기능이 멈출 수 있습니다.

## 설치

1. APK를 빌드합니다.

```sh
./gradlew assembleDebug
```

2. 기기에 설치합니다.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

3. LSPosed에서 `No Splash` 모듈을 켭니다.
4. scope에서 위 3개 앱을 선택합니다.
5. 기기를 재부팅하거나, 대상 앱을 강제 종료한 뒤 다시 엽니다.

## 빌드

```sh
./gradlew assembleDebug
```

결과물:

```text
app/build/outputs/apk/debug/app-debug.apk
```

가벼운 회귀 확인:

```sh
./scripts/check.sh
```

## 문제 해결

- 효과가 없으면 LSPosed에서 모듈이 켜져 있는지 먼저 확인하세요.
- scope에 대상 앱이 들어갔는지 확인하세요.
- 앱을 강제 종료한 뒤 다시 실행하세요.
- 그래도 안 되면 Xposed log에서 `NoSplash:` 로그를 확인하세요.
- NAVER Map에서 실제 UI가 사라진다면 시작 이미지 휴리스틱이 너무 넓게 잡힌 상태일 수 있습니다. 이 경우 정확한 resource ID 기반 hook으로 좁혀야 합니다.

## 비상정지

문제가 생기면 LSPosed에서 이 모듈을 끄고 재부팅하세요. APK를 삭제해도 됩니다.

```sh
adb uninstall com.marierie.nosplash
```

## 주의 사항

- 이 모듈은 광고 서버나 앱 데이터를 수정하지 않습니다.
- Android starting window 자체를 없애지는 않습니다.
- 루팅/Xposed 환경은 항상 기기별 차이가 있습니다. 실제 기기에서 확인하고 쓰세요.
- `apks/`와 `analysis/`는 로컬 분석 자료라 저장소에 포함하지 않습니다.

## 라이선스

아직 라이선스 파일이 없습니다.
