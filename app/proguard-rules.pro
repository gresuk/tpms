-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Room's generated database accessors and annotated entities.
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Preserve serialized fields where @SerializedName is used.
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# DUDU Extension Binder/AIDL contract must retain its IPC names and Parcelable CREATOR.
-keep class com.wow.carlauncher.widget.MainService { *; }
-keep class com.wow.dudu.commonBridge.** { *; }
