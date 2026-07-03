# ReadMate — 당신만의 독서메이트

소프트웨어 설계 및 실습 텀프로젝트 | Software Application Project

### 소개

ReadMate는 책 검색부터 찜/완독 관리, 리뷰 작성, 감정 분석까지 지원하는 스마트 독서 기록 안드로이드 앱입니다. Naver 책 검색 API로 원하는 책을 찾고, Google Translate API로 외국어 책 정보를 번역하며, 온디바이스 머신러닝 모델로 작성한 리뷰의 감정(긍정/부정)을 자동 분류합니다.

### 주요 기능

- 회원가입 및 로그인 (Firebase Authentication)
- 책 검색 및 추적 (Naver 책 검색 API)
- 책 정보 번역 (Google Translate API)
- 찜한 책 · 완독 책 관리
- 리뷰 및 평점 작성 (카메라/갤러리 연동)
- 리뷰 감정 분석 (TFLite 온디바이스 모델)

### 구현 기능 상세

| 기능 | 설명 |
|---|---|
| 로그인/회원가입 | Firebase Authentication 사용, 비밀번호 6자리 이상, 계정별 책장 자료 관리 (RegisterActivity) |
| 책 검색 | Naver 책 검색 API로 검색어 관련 책 20권을 RecyclerView에 표시 (MainActivity) |
| 책 상세 정보 | 찜(하트) · 완독(체크) · 리뷰 쓰기 버튼, 번역 아이콘 제공 (BookDetailActivity) |
| 내 책장 | 찜한 책 / 완독한 책을 ViewPager로 구현, 양방향 Intent로 전환 (MyBooksActivity, LikedBooksFragment, CompletedBooksFragment) |
| 리뷰 작성 | 5점 만점 평점, 리뷰 텍스트, 카메라/갤러리로 사진 첨부 (ReviewActivity) |
| 내가 쓴 리뷰 | text_classification_v2.tflite로 긍정(초록)/부정(빨강) 분류 후 목록 표시 (MyReviewsActivity) |

### 기술 스택

- **언어**: Kotlin
- **UI**: Jetpack (RecyclerView, Fragment, ViewPager2 + TabLayoutMediator)
- **비동기 처리**: Coroutine (lifecycleScope, withContext로 IO 작업 백그라운드 처리)
- **인증/DB**: Firebase Authentication, Firestore
- **외부 API**: Naver 책 검색 API, Google Translate API
- **머신러닝**: TensorFlow Lite (text_classification_v2.tflite, NLClassifier)
- **외부 앱 연동**: 카메라, 갤러리 (권한 처리 포함)

### 역할 분담

**따다소**
- 전체적인 UI/UX와 Jetpack 라이브러리를 활용한 화면 및 흐름 설계
- Activity 간 데이터 전달 및 UI 반응형 기능, 비동기 처리 구현
- 외부 앱(카메라, 갤러리) 연동 및 개인 책장(리뷰/완독 창) 구성
- Text Classification ML 모델을 사용한 리뷰 감정 분류 기능 구현

**박소영**
- 회원가입/로그인 및 사용자 책장 정보 관리 등 전체적인 Firebase Authentication/DB 구성
- 책 검색(Naver 책 검색 API) 연동 및 책 검색 기능 구현
- Google Translate API를 사용한 책 정보 번역 기능 구현

---

### Overview

ReadMate is a smart reading-log Android app that supports book search, wishlist/completed-book management, review writing, and sentiment analysis. It uses the Naver Book Search API to find books, the Google Translate API to translate book information, and an on-device machine learning model to automatically classify review sentiment (positive/negative).

### Key Features

- Sign up and login (Firebase Authentication)
- Book search and tracking (Naver Book Search API)
- Book information translation (Google Translate API)
- Wishlist and completed-book management
- Review and rating (with camera/gallery integration)
- Review sentiment analysis (on-device TFLite model)

### Feature Details

| Feature | Description |
|---|---|
| Login/Signup | Firebase Authentication, password 6+ characters, per-account bookshelf data (RegisterActivity) |
| Book Search | Displays 20 books related to the search query via RecyclerView using the Naver Book Search API (MainActivity) |
| Book Detail | Like (heart), completed (check), and review buttons, plus a translation icon (BookDetailActivity) |
| My Bookshelf | Wishlist and completed books implemented with ViewPager, bidirectional Intent navigation (MyBooksActivity, LikedBooksFragment, CompletedBooksFragment) |
| Write Review | 5-star rating, review text, photo attachment via camera/gallery (ReviewActivity) |
| My Reviews | Classifies reviews as positive (green) or negative (red) using text_classification_v2.tflite (MyReviewsActivity) |

### Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack (RecyclerView, Fragment, ViewPager2 + TabLayoutMediator)
- **Async**: Coroutine (lifecycleScope, withContext for background IO)
- **Auth/DB**: Firebase Authentication, Firestore
- **External APIs**: Naver Book Search API, Google Translate API
- **Machine Learning**: TensorFlow Lite (text_classification_v2.tflite, NLClassifier)
- **External App Integration**: Camera, Gallery (with permission handling)

### Team Roles

**Thadar Soe**
- Overall UI/UX and screen flow design using Jetpack libraries
- Data passing between Activities, responsive UI features, async processing
- Camera/gallery integration and personal bookshelf (review/completed) screens
- Review sentiment classification using a Text Classification ML model

**Park So-Young**
- Firebase Authentication/DB setup for signup, login, and bookshelf data management
- Book search feature integration using the Naver Book Search API
- Book information translation using the Google Translate API

## License

TBD
