import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val ciBuildNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orElse("1").get()
val releaseStoreFile = rootProject.layout.projectDirectory.file("app/build/signing/release.jks")
val encodedKeystore = providers.environmentVariable("SITELEAD_KEYSTORE_BASE64")
val keystorePassword = providers.environmentVariable("SITELEAD_KEYSTORE_PASSWORD")
val keyAliasValue = providers.environmentVariable("SITELEAD_KEY_ALIAS")
val keyPasswordValue = providers.environmentVariable("SITELEAD_KEY_PASSWORD")

val hasSigningSecrets = listOf(encodedKeystore, keystorePassword, keyAliasValue, keyPasswordValue)
    .all { it.isPresent && it.get().isNotBlank() }

android {
    namespace = "com.example.sitelead"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.sitelead"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0-foundation"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BUILD_NUMBER", "\"$ciBuildNumber\"")
    }

    signingConfigs {
        if (hasSigningSecrets) {
            create("release") {
                storeFile = releaseStoreFile.asFile
                storePassword = keystorePassword.get()
                keyAlias = keyAliasValue.get()
                keyPassword = keyPasswordValue.get()
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }

    buildTypes {
        debug {
            // Debug APK is for local development only. CI publishes the permanently signed release APK.
        }
        release {
            isMinifyEnabled = false
            if (hasSigningSecrets) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

tasks.register("verifyReleaseSigning") {
    doLast {
        check(hasSigningSecrets) {
            "Permanent release signing is not configured. Add SITELEAD_KEYSTORE_BASE64, SITELEAD_KEYSTORE_PASSWORD, SITELEAD_KEY_ALIAS and SITELEAD_KEY_PASSWORD as GitHub Actions secrets. No debug-signing fallback is allowed."
        }
        val output = releaseStoreFile.asFile
        check(output.isFile && output.length() > 0L) {
            "Verified release keystore is missing or empty at ${output.absolutePath}. The CI decode-and-keytool validation step must run before assembleRelease."
        }
    }
}

// validateSigningRelease runs before packageRelease; make key preparation a
// direct prerequisite of validation to avoid task-graph ordering races.
tasks.matching { it.name == "validateSigningRelease" || it.name == "assembleRelease" }.configureEach {
    dependsOn("verifyReleaseSigning")
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
