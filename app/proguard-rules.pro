# Conserva las anotaciones (@SerializedName, @GET, @POST) y tipos de datos genéricos (como List)
-keepattributes Signature, *Annotation*

# Evita que R8 cambie el nombre de tus clases y variables en model/ para que coincidan con el JSON
-keep class com.example.flower__shop.model.** { *; }

# Mantiene las clases internas de Gson necesarias para convertir listas de JSON a objetos Kotlin
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Conserva la información de errores y clases internas necesarias para las llamadas de red
-keepattributes Exceptions, InnerClasses, Deprecated, SourceFile, LineNumberTable, EnclosingMethod

# Evita que R8 borre los métodos de conexión (@GET, @POST, etc.) en tu interfaz ApiService
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Silencia advertencias internas de las librerías de red OkHttp y Okio al compilar
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# Protege las clases de configuración de Glide para cargar y guardar imágenes en caché
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}

# Conserva los lectores de formato de imagen que usa Glide internamente
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}

# Evita errores de compilación por funciones opcionales no usadas del reproductor de audio y video
-dontwarn com.google.android.exoplayer2.**
-dontwarn androidx.media3.**