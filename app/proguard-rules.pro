-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.tpms.app.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# USB / serialization used in settings export
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# DUDU Extension IPC contract (DUDU flavor only)
-keep class com.wow.carlauncher.widget.MainService { *; }
-keep class com.wow.dudu.commonBridge.** { *; }
