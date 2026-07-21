# -----------------------------------------
# Debuggable stack trace
# -----------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Annotation metadata
-keepattributes *Annotation*

# -----------------------------------------
# WorkManager
# -----------------------------------------
# Worker 클래스는 이름 기반/리플렉션 경로로 생성될 수 있으므로 유지
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.work.Worker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }

# HiltWorker 사용 시
-keep class androidx.hilt.work.** { *; }

# -----------------------------------------
# Glance AppWidget
# -----------------------------------------
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }

# -----------------------------------------
# Kotlin Serialization 사용 시
# -----------------------------------------
# JSON 공지사항 등 kotlinx.serialization을 쓰는 경우,
# @Serializable 클래스가 release에서 깨질 때만 앱 패키지 DTO 범위로 유지
-keep class com.jsworld.android.correspondent.**Dto { *; }
-keep class com.jsworld.android.correspondent.**Response { *; }

# -----------------------------------------
# Retrofit / OkHttp
# -----------------------------------------
# 보통 별도 keep 불필요.
# Gson을 쓰는 경우에만 DTO keep 필요.
# kotlinx.serialization / Moshi codegen이면 대체로 불필요.