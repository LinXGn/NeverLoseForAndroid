@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.application")
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.ksp)
}

setupApp()

val collectLicenseNotices = tasks.register<Sync>("collectLicenseNotices") {
    from(rootProject.projectDir) {
        include("COPYING", "LICENSE", "NOTICE.md", "AUTHORS", "libcore/LICENSE", "xray/LICENSE",
            "sing-box/LICENSE", "sing-box/common/ja3/LICENSE")
        into("licenses")
    }
    into(layout.buildDirectory.dir("generated/notices"))
}

val verifyXray by tasks.registering {
    doLast {
        for (abi in listOf("arm64-v8a", "armeabi-v7a", "x86_64")) {
            check(file("libs/xray/$abi/libnlxray.so").isFile) {
                "Missing Xray for $abi. Run bash xray/build.sh from the repository root."
            }
        }
    }
}

tasks.named("preBuild") { dependsOn(collectLicenseNotices, verifyXray) }

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "com.neverlose.android"

    defaultConfig {
        vectorDrawables.useSupportLibrary = true
    }

    androidResources {
        localeFilters += listOf("en", "zh-rCN", "zh-rTW", "in", "ja", "ru", "tr")
        generateLocaleConfig = true
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    ksp {
        arg("room.incremental", "true")
        arg("room.schemaLocation", "$projectDir/schemas")
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
        compose = true
        aidl = true
    }

    sourceSets.getByName("main").jniLibs.srcDir("libs/xray")
    sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/notices"))

    packaging {
        jniLibs {
            // Embed mmap-ready libraries. Optional plugin executables require extraction.
            useLegacyPackaging = fileTree("executableSo") { include("**/*.so") }.files.isNotEmpty()
        }
    }

    lint {
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("com.google.protobuf:protobuf-java-util:3.25.5") {
        exclude(group = "com.google.guava", module = "guava") // Use the Android variant declared below.
    }
    testImplementation("org.json:json:20240303")
    testImplementation("junit:junit:4.13.2")
    implementation(fileTree("libs"))

    // Kotlin & Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // AndroidX Core & UI
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.work.multiprocess)

    // Jetpack Compose & Material 3 Expressive
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Google Material & Utilities
    implementation(libs.google.material)
    implementation(libs.google.gson)
    implementation(libs.google.guava)

    // Preference & Widgets
    implementation(libs.preferencex)
    implementation(libs.preferencex.simplemenu)
    implementation(libs.recyclerview.fastscroll) {
        exclude(group = "androidx.recyclerview")
        exclude(group = "androidx.appcompat")
    }

    // Media, Editor & Tools
    implementation(libs.glide)
    implementation(libs.ucrop)
    implementation(libs.speedviewlib)
    implementation(libs.zxing.lite)
    implementation(libs.bundles.editorkit)

    // Networking & Serialization
    implementation(libs.okhttp)
    implementation(libs.snakeyaml)
    implementation(libs.process.phoenix)
    implementation(libs.kryo)
    implementation(libs.ini4j)

    // Room & Migrations
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.roomigrant.lib)
    ksp(libs.roomigrant.compiler)

    // Desugaring
    coreLibraryDesugaring(libs.desugar.jdk.libs)
}

// Static launcher shortcuts must target the installed variant, including debug builds.
androidComponents.onVariants { variant ->
    variant.resValues.put(
        variant.makeResValueKey("string", "shortcut_application_id"),
        variant.applicationId.map { com.android.build.api.variant.ResValue(it) }
    )
}
