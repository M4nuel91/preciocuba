# osmdroid usa reflection ligera para teselas y estilos; se conserva para evitar
# problemas en tiempo de ejecucion con R8.
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**
