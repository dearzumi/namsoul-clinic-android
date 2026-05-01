# 남서울내과 (Namsoul Clinic) — Android

병원 포털을 보여 주는 Kotlin WebView 앱입니다.

## 다른 PC에서 빌드

1. `local.properties.example`을 참고해 `local.properties`를 만들고 `sdk.dir`을 Android SDK 경로로 설정합니다.
2. `./gradlew assembleDebug` 또는 Android Studio에서 엽니다.

## GitHub에 올리기 (한 번만)

저장소 루트에서 **먼저** `gh auth login`으로 로그인한 뒤, 아래 **둘 중 하나**만 실행하면 됩니다.

PowerShell에서 실행 정책 때문에 `.ps1`이 막히면 **배치 파일**을 쓰세요:

```powershell
cd C:\Users\Administrator\repos\namsoul-clinic-android
.\scripts\push-to-github.cmd
```

또는 한 줄로:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\push-to-github.ps1
```

또는 수동으로 빈 저장소를 만든 다음:

```powershell
git remote add origin https://github.com/dearzumi/저장소이름.git
git push -u origin main
```

`git push` 시 GitHub 계정(`dearzumi`)으로 로그인하면 됩니다.
