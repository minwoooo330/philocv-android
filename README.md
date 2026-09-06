# PhiloCV

매일 던져지는 철학적 질문에 답하며, 그 답변들을 AI가 분석해 "가치관 기반 자기소개"를 만들어 주는 안드로이드 앱.
(PhiloCV = Philosophy + CV)

- 언어/환경: Kotlin, Android (minSdk 24 / targetSdk 34)
- 화면: 홈 / 기록 / 나의 철학 (3개 탭) + 설정 + 답변 상세

## 실행 방법

1. Android Studio에서 이 저장소를 연다.
2. Gradle 동기화가 끝나면 에뮬레이터 또는 실기기에서 `app`을 실행한다.
   - `local.properties`는 Android Studio가 처음 열 때 SDK 경로로 자동 생성되므로 별도 설정이 필요 없다.

## AI 분석 기능을 쓰려면 Gemini API 키가 필요합니다

"오늘의 인사이트"와 "나의 철학(종합 분석)" 기능은 Google Gemini API를 호출한다.
API 키를 코드에 넣지 않았으므로 직접 발급받아 앱 설정 화면에 입력해야 동작한다.

1. Google AI Studio 접속 → https://aistudio.google.com/app/apikey
2. 구글 계정으로 로그인 후 "Create API key" 클릭, 생성된 키 복사
3. 앱 실행 → 우측 상단 설정(톱니바퀴) 메뉴 → "Gemini API 키" 칸에 붙여넣고 저장

키가 없어도 질문 답변, 기록 저장, 8개 영역 체크, 알림은 정상 동작하며 AI 분석 부분에서만
"API 키를 입력해주세요" 안내가 표시된다. 사용 모델은 `gemini-2.5-flash`.

## 주요 기능

| 기능 | 위치 | 설명 |
|------|------|------|
| 오늘의 질문 답변 | 홈 탭 | 질문에 답하고 "답변 저장하기" → AI 인사이트 표시 후 20초 뒤 다음 질문 |
| 인생 8개 영역 | 홈 탭 상단 | 오늘 답변한 영역에 체크 아이콘 표시 (일상/일/관계/선택/윤리/성장/실패/협업) |
| 기록 보기 | 기록 탭 | 작성한 모든 답변을 최신순으로, 클릭 시 상세 |
| 종합 분석 | 나의 철학 탭 | 누적 답변을 AI가 분석해 가치관 자기소개 생성 |
| 알림 + 바로 답변 | 설정 → 알림 시각 | 매일 지정 시각에 질문 알림, 알림에서 "바로 답변하기"로 직접 입력 |

알림은 시각을 기다리지 않고 확인할 수 있도록 설정 화면에 "테스트 알림 보내기" 버튼을 두었다.
알림창의 "바로 답변하기"로 답변을 입력하면 앱을 열지 않아도 기록 탭에 저장된다.

## 프로젝트 구조

```
app/src/main/java/com/example/philocv/
├── MainActivity.kt              3탭 ViewPager2 + TabLayout 호스트
├── data/                        Question, Answer, QuestionBank, DBHelper (SQLite)
├── network/GeminiClient.kt      Gemini API 호출, 코루틴 비동기 처리
├── notification/                AlarmScheduler, AlarmReceiver, NotificationHelper, ReplyReceiver
├── ui/                          home / history / summary 프래그먼트, ViewPagerAdapter
├── detail/                      답변 상세 화면
└── util/PrefManager.kt          SharedPreferences 래퍼
```

## 사용한 안드로이드 기술

- Activity / Fragment / ViewPager2 + TabLayout
- SQLite (SQLiteOpenHelper, ContentValues, query)
- SharedPreferences (설정 저장)
- Notification (NotificationChannel + NotificationCompat) + PendingIntent
- AlarmManager (매일 반복 알람)
- BroadcastReceiver (알람 수신, 알림 RemoteInput 답변 수신)
- RemoteInput (알림에서 직접 답변 입력)
- Coroutine (네트워크 비동기 처리)
- GridLayout (인생 8개 영역 2x4 배치)
- 런타임 권한 (POST_NOTIFICATIONS), 옵션 메뉴, 명시적 인텐트
