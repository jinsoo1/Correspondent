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

# WorkManager 가 작업 실행 시 리플렉션으로 생성하는 InputMerger.
# R8 full mode 에서 기본 생성자가 제거되면 모든 작업이 실행 전에 실패한다.
-keep class * extends androidx.work.InputMerger { <init>(); }

# HiltWorker 사용 시
-keep class androidx.hilt.work.** { *; }

# @HiltWorker 의 주입 배관(모듈·AssistedFactory·집계 클래스)이 R8 에 제거되면
# 릴리스에서 HiltWorkerFactory 가 워커를 찾지 못해 작업이 실패한다.
-keep class **_HiltModule { *; }
-keep class **_HiltModules { *; }
-keep class **_HiltModules$* { *; }
-keep class **_AssistedFactory { *; }
-keep class **_AssistedFactory_Impl { *; }
-keep class hilt_aggregated_deps.** { *; }
-keep class * implements androidx.hilt.work.WorkerAssistedFactory { *; }

# WorkManager 커스텀 초기화(Configuration.Provider) 경로 유지
-keep class * implements androidx.work.Configuration$Provider {
    public androidx.work.Configuration getWorkManagerConfiguration();
}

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