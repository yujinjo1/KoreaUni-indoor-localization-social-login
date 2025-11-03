# 고려대 실내측위 앱 - 소셜 로그인 기능

## 🔑 구현 내용
- **Google 로그인**: Google Sign-In API + Firebase Authentication을 이용해 계정 선택 후 ID Token 검증  
- **Kakao 로그인**: Kakao SDK 기반 사용자 인증 및 닉네임, 이메일 정보 불러오기  
- **Naver 로그인**: Naver Developers OAuth 2.0 기반 인증, Access Token 검증 및 사용자 프로필 연동  
- 세 가지 로그인 모두 인증 완료 후 공통 홈 화면으로 전환되도록 구성

## 📂 주요 파일
- `MainActivity.kt` : Google / Kakao / Naver 로그인 통합 로직
- `google-services.json` : Firebase 연동 설정 파일
- `build.gradle` : SDK 및 의존성 설정

## 🧠 개발 환경
- Android Studio Koala
- Kotlin 1.9+
- minSdk 24 / targetSdk 36

## 📦 사용 라이브러리
- `com.google.android.gms:play-services-auth` (Google 로그인)
- `com.kakao.sdk:v2-user` (Kakao 로그인)
- `com.navercorp.nid:oauth` (Naver 로그인)
- `com.google.firebase:firebase-auth` (Firebase 인증)

## 🚀 구현 요약
- 단일 로그인 화면에서 Google / Kakao / Naver 중 하나를 선택
- 인증 완료 후 Firebase에 사용자 등록 또는 로그인
- 로그인 성공 시 공통 Home 화면으로 이동
