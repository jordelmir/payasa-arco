plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val externalBuildDir = gradle.gradleUserHomeDir.resolve(
    "project-builds/${rootProject.name.replace(" ", "_")}/${project.path.replace(':', '_')}"
)
layout.buildDirectory.set(externalBuildDir)

android {
    namespace = "com.elysium369.payasaarco.core.database"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

val roomSchemaDir = externalBuildDir.resolve("room-schemas")

room {
    // Keep schemas outside the repo path so KSP does not choke on spaces in the workspace path.
    schemaDirectory(roomSchemaDir.path)
}

dependencies {
    implementation(project(":core:core-domain"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
