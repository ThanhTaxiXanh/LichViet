-keep class com.lichviet.calendar.data.weather.dto.** { *; }
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.lichviet.calendar.**$$serializer { *; }
-keepclassmembers class com.lichviet.calendar.** {
    *** Companion;
}
