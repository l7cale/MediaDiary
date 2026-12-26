# 保留所有业务代码类名和成员
-keep class com.example.mediadiary.** { *; }

# Room 数据库框架保留
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class * implements androidx.room.Dao
-keep class androidx.sqlite.db.** { *; }

# Material 组件保留
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# AndroidX 基础组件保留
-keep class androidx.appcompat.** { *; }
-keep class androidx.recyclerview.widget.** { *; }

# 注解与泛型签名保留
-keepattributes *Annotation*
-keepattributes Signature

# 忽略系统类警告
-dontwarn android.**
