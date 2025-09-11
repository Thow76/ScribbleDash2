plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    id("jacoco")  // JaCoCo plugin for test coverage
}

android {
    namespace = "com.example.scribbledash2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.scribbledash2"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Enable test coverage for debug builds
            isTestCoverageEnabled = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }

    // This ensures coverage data is properly generated for Compose
    testCoverage {
        jacocoVersion = "0.8.11" // Updated to support newer Java versions
    }
}

// JaCoCo configuration
jacoco {
    toolVersion = "0.8.11" // Match with testCoverage.jacocoVersion above
}

// Fixed JaCoCo test report task
tasks.register<JacocoReport>("jacocoTestReport") {
    group = "Reporting"
    description = "Generate Jacoco coverage reports after running tests"

    // Only attempt to generate report if tests have run
    // Comment out connectedDebugAndroidTest if you only want unit test coverage
    dependsOn("testDebugUnitTest", "connectedDebugAndroidTest")
    //dependsOn()

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco"))
    }

    // Files to exclude from coverage report
    val excludes = listOf(
        // Android
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        // Kotlin generated
        "**/*MapperImpl*.*",
        "**/*\$ViewInjector*.*",
        "**/*\$ViewBinder*.*",
        // Compose generated
        "**/*ComposableSingletons*.*",
        "**/*_Factory*.*",
        "**/*Composable*.*",
        "**/*Preview*.*",
        // Tests
        "**/*Test*.*",
        "**/test/**"
    )

    // Search for class files
    val javaClasses = fileTree(layout.buildDirectory) {
        include(
            "**/classes/*/debug/**/*.class"
        )
        exclude(excludes)
    }

    val kotlinClasses = fileTree(layout.buildDirectory) {
        include(
            "**/tmp/kotlin-classes/debug/**/*.class"
        )
        exclude(excludes)
    }

    classDirectories.setFrom(files(
        javaClasses,
        kotlinClasses
    ))

    // Source directories for coverage report
    sourceDirectories.setFrom(files(
        "${project.projectDir}/src/main/java",
        "${project.projectDir}/src/main/kotlin"
    ))

    // Look for execution data files in multiple possible locations
    val execDataFiles = fileTree(layout.buildDirectory) {
        include(
            // Unit test data
            "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
            "jacoco/testDebugUnitTest.exec",
            // Instrumented test data
            "outputs/code_coverage/debugAndroidTest/connected/**/*.ec",
            "outputs/connected_android_test_coverage/debugAndroidTest/connected/**/*.ec"
        )
    }

    // Only include files that exist
    executionData.setFrom(execDataFiles.filter { it.exists() })

    // Handle error if no execution data is found
    doFirst {
        val execFiles = executionData.files.filter { it.exists() }
        executionData.files.forEach { file ->
            println("JaCoCo execution file: ${file.absolutePath} (exists: ${file.exists()})")
        }
        if (execFiles.isEmpty()) {
            logger.warn("No JaCoCo execution data found. Run tests first.")
            throw GradleException("No JaCoCo execution data files found. Run tests before generating coverage report.")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.arch.core.testing)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.navigation.testing)
    androidTestImplementation(libs.mockito.kotlin)
    androidTestImplementation(libs.mockito.android)
    androidTestImplementation(libs.androidx.ui.test)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
