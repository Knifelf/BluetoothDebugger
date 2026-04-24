# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep Kotlin Serialization
-keepclassmembers class * {
   kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class club.knifelf.bluetooth.debuger.**$$serializer { *; }
-keepclasseswithmembers class club.knifelf.bluetooth.debuger.** {
    kotlinx.serialization.json.JsonElement *;
}

# Keep BLE Logging data classes for serialization
-keep class club.knifelf.bluetooth.debuger.data.datasource.Ble** { *; }
-keep class club.knifelf.bluetooth.debuger.ui.mvi.** { *; }

# Keep MVI pattern classes
-keep class club.knifelf.bluetooth.debuger.ui.viewmodel.** { *; }

# Keep Compose runtime classes
-keep class androidx.compose.runtime.** { *; }

# Optimize string operations (reduce constant field allocations)
-optimizationpasses 5
-allowaccessmodification

# Remove debugging info in release builds
-renamesourcefileattribute SourceFile
-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,*Annotation*,EnclosingMethod