# Keep Firestore POJOs and @Keep classes from R8 stripping
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepclassmembers class com.example.data.model.** { *; }
-keep @androidx.annotation.Keep class * { *; }
