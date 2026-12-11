plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false
}

// El proyecto vive dentro de OneDrive, que bloquea archivos mientras sincroniza
// y hace fallar la compilación. Los archivos de compilación se generan fuera:
allprojects {
    layout.buildDirectory.set(
        File(System.getProperty("user.home"), "MisPasos-build/${project.name}")
    )
}
