[RUN 샤밧 위젯 안드로이드 앱(APK) 빌드 방법]

이 폴더에는 아래 4가지가 모두 포함되어 있습니다.
1. 모바일 화면 & 달력 가독성이 개선된 최신 shabbat_desktop_widget.html
2. RUN (RUTH UNITED NAOMI) 샤밧 앱 아이콘 (모든 해상도 mipmap 적용)
3. 앱이 꺼져 있어도 울리는 안드로이드 네이티브 샤밧 알람 (AlarmManager)
4. GitHub 자동 APK 빌드 워크플로 (.github/workflows/build-apk.yml)

---
[방법 A] PC 프로그램 설치 없이 GitHub에서 2분 만에 APK 받기 (가장 쉬움)
1. 이 압축 파일을 PC에서 압축 해제합니다.
2. GitHub(github.com)에 로그인해 새 저장소(New repository)를 하나 만듭니다.
3. 압축 푼 폴더 안의 모든 파일(숨김 폴더 .github 포함!)을 저장소에 업로드(또는 git push)합니다.
4. GitHub 저장소 상단 [Actions] 탭을 누르면 "Build Shabbat Widget APK"가 자동 실행됩니다.
5. 약 2분 뒤 완료되면 맨 아래 [Artifacts] → "run-shabbat-widget-apk"를 눌러 app-debug.apk를 받으세요.

---
[방법 B] PC Android Studio에서 직접 APK 만들기
1. PC에서 Android Studio를 실행하고 [Open]으로 이 폴더를 엽니다.
2. Gradle 동기화가 끝나면 상단 메뉴 [Build] → [Build Bundle(s) / APK(s)] → [Build APK(s)]를 클릭합니다.
3. 완료 알림의 [locate]를 누르면 app-debug.apk 파일이 바로 열립니다.
