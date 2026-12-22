import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    jacoco
}

android {
    namespace = "com.toanbb.bankqrwidget"
    compileSdk = 36
    ndkVersion = "27.3.13750724"

    defaultConfig {
        applicationId = "com.toanbb.bankqrwidget"
        minSdk = 26
        targetSdk = 36
        versionCode = (project.findProperty("appVersionCode") as String?)?.toIntOrNull() ?: 15
        versionName = (project.findProperty("appVersionName") as String?) ?: "0.4.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("playStore") {
            dimension = "distribution"
            buildConfigField("boolean", "ENABLE_GITHUB_APK_UPDATE", "false")
        }
        create("github") {
            dimension = "distribution"
            buildConfigField("boolean", "ENABLE_GITHUB_APK_UPDATE", "true")
        }
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) {
            keystorePropsFile.inputStream().use { load(it) }
        }
    }
    val releaseKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
        ?: keystoreProps.getProperty("storeFile")
    val releaseKeystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
        ?: keystoreProps.getProperty("storePassword", "")
    val releaseKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
        ?: keystoreProps.getProperty("keyAlias", "")
    val releaseKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        ?: keystoreProps.getProperty("keyPassword", "")

    if (!releaseKeystorePath.isNullOrBlank()) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    applicationVariants.all {
        outputs.all {
            val apkOutput = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            apkOutput.outputFileName = "bankqrwidget-v${versionName}.apk"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (!releaseKeystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            enableUnitTestCoverage = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

jacoco {
    toolVersion = "0.8.12"
}

val jacocoExclusions = listOf(
    "**/R.class",
    "**/R\$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "android/**/*.*",
    "**/*ComposableSingletons*.*",
    "**/*\$Companion.*",
    "**/com/toanbb/bankqrwidget/ui/theme/**",
    "**/com/toanbb/bankqrwidget/ui/settings/*Activity*.class",
    "**/com/toanbb/bankqrwidget/ui/settings/*Screen*.class",
    "**/com/toanbb/bankqrwidget/ui/settings/*Dialog*.class",
    "**/com/toanbb/bankqrwidget/ui/config/**",
    "**/com/toanbb/bankqrwidget/ui/onboarding/**",
    "**/com/toanbb/bankqrwidget/ui/scanner/**",
    "**/com/toanbb/bankqrwidget/ui/viewer/*Activity*.class",
    "**/com/toanbb/bankqrwidget/ui/viewer/QrCardExportHelper*.class",
    "**/com/toanbb/bankqrwidget/widget/**",
    "**/com/toanbb/bankqrwidget/lockscreen/**",
    "**/com/toanbb/bankqrwidget/QrWidgetApp*.class",
    "**/com/toanbb/bankqrwidget/data/SharedPreferencesLocalStorage*.class",
    "**/com/toanbb/bankqrwidget/data/InternalImageStore*.class",
    "**/com/toanbb/bankqrwidget/data/BackupZipManager*.class",
    "**/com/toanbb/bankqrwidget/data/BankLogoLoader*.class",
    "**/com/toanbb/bankqrwidget/ui/settings/AppShortcutHelper*.class",
    "**/com/toanbb/bankqrwidget/ui/settings/BiometricAuthHelper*.class",
    "**/com/toanbb/bankqrwidget/data/update/ApkInstaller*.class",
    "**/com/toanbb/bankqrwidget/data/update/PlayInAppUpdateHelper*.class"
)

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testGithubDebugUnitTest")
    group = "verification"
    description = "Generate JaCoCo XML and HTML coverage reports for debug unit tests."

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    val kotlinClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/githubDebug")) {
        exclude(jacocoExclusions)
    }
    val javaClasses = fileTree(layout.buildDirectory.dir("intermediates/javac/githubDebug/compileGithubDebugJavaWithJavac/classes")) {
        exclude(jacocoExclusions)
    }

    classDirectories.setFrom(files(kotlinClasses, javaClasses))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include(
                "jacoco/testGithubDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/githubDebugUnitTest/testGithubDebugUnitTest.exec"
            )
        }
    )
}

tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn("jacocoTestReport")
    group = "verification"
    description = "Verify JaCoCo minimum line coverage threshold."

    val kotlinClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/githubDebug")) {
        exclude(jacocoExclusions)
    }
    val javaClasses = fileTree(layout.buildDirectory.dir("intermediates/javac/githubDebug/compileGithubDebugJavaWithJavac/classes")) {
        exclude(jacocoExclusions)
    }

    classDirectories.setFrom(files(kotlinClasses, javaClasses))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include(
                "jacoco/testGithubDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/githubDebugUnitTest/testGithubDebugUnitTest.exec"
            )
        }
    )

    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.zxing.core)
    implementation(libs.play.app.update.ktx)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
