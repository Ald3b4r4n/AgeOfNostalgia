# O SDL e o motor chamam métodos Java por JNI: nada do SDL pode ser renomeado.
-keep class org.libsdl.app.** { *; }
-keep class org.openaok.game.** { *; }
-keep class io.github.ald3b4r4n.nostalgia.android.Prep { *; }
-dontwarn org.libsdl.app.**
