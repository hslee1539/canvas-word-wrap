# Canvas Word Wrap

이 프로젝트는 전체 화면 크기의 비트맵을 생성하고 1초마다 미리 정의된 문장을 교체하며 표시하는 간단한 안드로이드 애플리케이션입니다. `Canvas.drawTextWrap` 확장 함수를 통해 비트맵 위에 표시되는 텍스트는 자동으로 줄바꿈 처리됩니다.

## 주요 기능
- 액티비티가 시작되면 디스플레이 크기에 맞는 비트맵을 생성하고 ImageView에 표시합니다.
- 1초 주기로 10개의 한국어 문장을 순환하며 비트맵 내용을 교체합니다.
- `Canvas.drawTextWrap` 확장 함수를 사용해 텍스트를 자동 개행하여 렌더링합니다.

## 개발 환경 준비
1. **OpenJDK 설치**  
   Android Gradle 플러그인은 JDK 17 이상을 요구합니다. 예를 들어 Ubuntu 환경이라면 `sudo apt-get install openjdk-17-jdk` 명령을 사용할 수 있습니다.
2. **Android SDK 설치**  
   [Android Command Line Tools](https://developer.android.com/studio#downloads)를 내려받아 SDK Manager(`sdkmanager`)를 설치한 뒤 다음 구성 요소를 설치하세요.
   ```bash
   sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
   ```
3. **환경 변수 또는 local.properties 설정**  
   SDK 경로가 `/opt/android-sdk`라면 아래와 같이 설정합니다.
   ```properties
   # local.properties
   sdk.dir=/opt/android-sdk
   ```
   또는 셸 환경 변수로 `ANDROID_SDK_ROOT`를 지정할 수 있습니다.
4. **Gradle 빌드 실행**  
   프로젝트 루트에서 다음 명령으로 단위 테스트와 APK 생성을 수행합니다.
   ```bash
   gradle test
   gradle assembleDebug
   ```

## 알림
- 네트워크가 차단된 환경에서는 Android Gradle 플러그인 및 각종 의존성을 내려받을 수 없어 빌드가 실패할 수 있습니다. 이 경우 프록시 설정 또는 오프라인 저장소를 통해 필요한 패키지를 사전에 확보해야 합니다.
- 에뮬레이터나 실제 기기에서 앱을 실행하려면 디버그 APK(`app/build/outputs/apk/debug/app-debug.apk`)를 설치하면 됩니다.

## 실행 화면
다음은 API 21 에뮬레이터에서 앱을 실행한 모습입니다.

![Canvas Word Wrap 실행 화면](artifacts/emulator_screenshot.png)

## GitHub 업로드 안내
레포지토리에 원격(`origin`)이 설정되어 있지 않으면 GitHub에 어떤 파일도 올라가지 않습니다. 아래 절차로 원격을 확인하고, 스크린샷만 우선 푸시할 수 있습니다.

1. 원격 저장소 확인
   ```bash
   git remote -v
   ```
   출력이 비어 있다면 다음 명령으로 GitHub 원격을 추가합니다.
   ```bash
   git remote add origin https://github.com/<user>/<repo>.git
   ```
2. 스크립트 실행 시 주의 사항
   - PNG 외 다른 파일이 수정된 상태라면 스크립트가 즉시 종료됩니다. 먼저 다른 변경 사항을 커밋하거나 되돌려 주세요.
   - GitHub 인증(PAT, SSH 키 등)이 설정되어 있지 않으면 푸시 단계에서 실패 메시지가 출력됩니다. 이 경우 `git push`를 직접 실행해 정확한 오류를 확인하고 자격 증명을 갱신하세요.
3. 스크린샷만 커밋하고 푸시
   ```bash
   ./scripts/publish_png_only.sh \
     --remote origin \
     --branch screenshot/update-2024-05-01 \
     --base main \
     --message "Update emulator screenshot asset"
   ```
   - `--branch`로 새 브랜치를 지정하면 현재 작업 브랜치를 변경하고, 동일한 이름의 브랜치가 없으면 `--base`에서 지정한 기준 브랜치(기본: `main`)에서 자동으로 분기합니다.
   - 기본 옵션을 사용하고 싶다면 스크립트를 인자 없이 실행하면 됩니다. (`origin`, 현재 체크아웃된 브랜치, "Update emulator screenshot asset")
   - 이미 존재하는 브랜치에 이어서 커밋하고 싶다면 `--branch`에 동일한 이름을 지정하면 됩니다.
4. GitHub에서 README 이미지 확인
   푸시 이후 GitHub 저장소 페이지를 새로고침하여 `artifacts/emulator_screenshot.png`가 포함됐는지, README의 “실행 화면” 섹션에서 이미지가 렌더링되는지 확인합니다.

