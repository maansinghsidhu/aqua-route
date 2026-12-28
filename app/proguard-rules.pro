# AquaRoute R8 Full-Mode ProGuard Keep Rules

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.aquaroute.domain.**$$serializer { *; }
-keep,includedescriptorclasses class com.northfield.aquaroute.data.**$$serializer { *; }
-keepclassmembers class com.northfield.aquaroute.** {
    *** Companion;
}

# Room Database & Entities (R8 Full Mode Constructor Preservation)
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase { <init>(...); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class com.northfield.aquaroute.data.local.** { <init>(...); }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-dontwarn com.google.errorprone.annotations.**

# Jetpack Glance Widget & Receivers
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { <init>(...); }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { <init>(...); }
-keep class * extends androidx.glance.appwidget.action.ActionCallback { <init>(...); }
-keep class * extends android.content.BroadcastReceiver { <init>(...); }

# Credential Manager
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
