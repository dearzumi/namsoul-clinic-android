# 남서울내과 (Namsoul Clinic) — Android

병원 포털을 보여 주는 Kotlin WebView 앱입니다.

## 다른 PC에서 빌드

1. `local.properties.example`을 참고해 `local.properties`를 만들고 `sdk.dir`을 Android SDK 경로로 설정합니다.
2. `./gradlew assembleDebug` 또는 Android Studio에서 엽니다.

## GitHub에 올리기 (한 번만)

터미널에서 **GitHub에 로그인한 뒤** 저장소 폴더에서:

```powershell
gh auth login
.\scripts\push-to-github.ps1
```

또는 수동으로 빈 저장소를 만든 다음:

```powershell
git remote add origin https://github.com/dearzumi/저장소이름.git
git push -u origin main
```

`git push` 시 GitHub 계정(`dearzumi`)으로 로그인하면 됩니다.
