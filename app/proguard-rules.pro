# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

-keepattributes SourceFile,LineNumberTable,Signature, *Annotation*, InnerClasses, EnclosingMethod

# Missing library rules to suppress R8 warnings
-dontwarn android.telephony.HwTelephonyManager
-dontwarn com.android.org.conscrypt.OpenSSLSocketImpl
-dontwarn com.huawei.android.os.BuildEx$VERSION
-dontwarn com.huawei.hianalytics.process.**
-dontwarn com.huawei.hms.framework.**
-dontwarn com.huawei.hms.hquic.**
-dontwarn com.huawei.hms.network.**
-dontwarn com.huawei.hms.support.hianalytics.**
-dontwarn com.huawei.hms.utils.HMSBIInitializer**
-dontwarn com.huawei.libcore.io.**
-dontwarn org.chromium.net.**

# Credential Manager and Google ID keep rules
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep interface androidx.credentials.** { *; }
-keep public class * extends androidx.credentials.Credential
-keep public class * extends androidx.credentials.GetCredentialResponse

# Google Play Services and Identity
-keep class com.google.android.gms.auth.api.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.common.internal.ReflectedParcelable { *; }
-keepnames class com.google.android.gms.common.internal.ReflectedParcelable
-keep class com.google.android.gms.auth.api.signin.internal.SignInHubActivity { *; }
-keep class com.google.android.gms.auth.api.signin.RevocationBoundService { *; }

# Prevent stripping of Credential Manager Play Services provider
-keep class androidx.credentials.playservices.** { *; }