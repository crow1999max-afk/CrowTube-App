-keepattributes Signature
-keepattributes *Annotation*

-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}