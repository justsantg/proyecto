import org.gradle.api.tasks.compile.JavaCompile

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
    
    // Ensure all Java compilation uses a modern language level to avoid
    // warnings about obsolete `source`/`target` values (for example from
    // plugin example modules that still default to 1.8).
    afterEvaluate {
        tasks.withType<JavaCompile>().configureEach {
            // Use Java 11 which is widely supported by Android Gradle Plugin
            // and avoids the 'source value 8 is obsolete' warnings.
            sourceCompatibility = "11"
            targetCompatibility = "11"
            // NOTE: --release option is NOT compatible with Android Gradle Plugin
            // because AGP needs to set bootclasspath for Android APIs.
            // We only set sourceCompatibility and targetCompatibility instead.
        }
    }
}

subprojects {
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
