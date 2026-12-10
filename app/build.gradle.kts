import dev.detekt.gradle.Detekt
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    jacoco
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.owasp.dependency.check)
    alias(libs.plugins.stability.analyzer)
}

val jacocoVersion = libs.versions.jacoco.get()

android {
    namespace = "com.finnvek.rowtool"
    buildToolsVersion = "37.0.0"
    testCoverage.jacocoVersion = jacocoVersion
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.finnvek.rowtool"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // This probe requires a separately prepared, manual launcher session.
        testInstrumentationRunnerArguments["notClass"] = "com.finnvek.rowtool.widget.WidgetLauncherProbeTest"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = false
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }

    testOptions {
        animationsDisabled = true
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

jacoco {
    toolVersion = jacocoVersion
}

val jacocoAnt = configurations.create("jacocoOfflineAnt")
dependencies.add(jacocoAnt.name, "org.jacoco:org.jacoco.ant:$jacocoVersion")
val dataCoverageClasses = layout.buildDirectory.dir("jacoco/data-classes")
val instrumentDataForCoverage =
    tasks.register("instrumentDataForCoverage") {
        group = "verification"
        description = "Instruments app classes loaded by Robolectric for coverage"
        notCompatibleWithConfigurationCache("Uses the Ant JaCoCo instrumenter at execution time")
        dependsOn("compileDebugKotlin")
        val compiledClasses =
            layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")
        inputs.dir(compiledClasses)
        outputs.dir(dataCoverageClasses)
        doLast {
            delete(dataCoverageClasses)
            ant.withGroovyBuilder {
                "taskdef"(
                    "name" to "instrument",
                    "classname" to "org.jacoco.ant.InstrumentTask",
                    "classpath" to jacocoAnt.asPath,
                )
                "instrument"("destdir" to dataCoverageClasses.get().asFile.path) {
                    "fileset"("dir" to compiledClasses.get().asFile.path) {
                        "include"("name" to "com/finnvek/rowtool/data/**/*.class")
                        "include"("name" to "com/finnvek/rowtool/domain/**/*.class")
                        "include"("name" to "com/finnvek/rowtool/widget/**/*.class")
                        "include"("name" to "com/finnvek/rowtool/AppLocaleStartup*.class")
                    }
                }
            }
        }
    }

tasks.withType<Test>().configureEach {
    jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
    if (name == "testDebugUnitTest") {
        notCompatibleWithConfigurationCache("Prepends offline-instrumented data classes at execution time")
        dependsOn(instrumentDataForCoverage)
        doFirst {
            classpath = files(dataCoverageClasses, classpath)
        }
    }
}

ktlint {
    version.set("1.8.0")
    android.set(true)
    coloredOutput.set(false)
    ignoreFailures.set(false)
    reporters {
        reporter(ReporterType.PLAIN)
        reporter(ReporterType.CHECKSTYLE)
    }
    filter {
        exclude("**/generated/**")
        exclude("**/build/**")
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    ignoreFailures = true
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    reports {
        checkstyle.required.set(true)
        html.required.set(false)
        markdown.required.set(false)
        sarif.required.set(true)
    }
}

// Yksi lähde OWASP-tietokannan polulle: security-check antaa sen
// DEPENDENCY_CHECK_DATA_DIRECTORY-muuttujassa, muuten käytetään projektin omaa oletusta.
val dependencyCheckDataDirectory: String =
    providers
        .environmentVariable("DEPENDENCY_CHECK_DATA_DIRECTORY")
        .orElse(
            rootProject.layout.projectDirectory
                .dir(".gradle/dependency-check-data")
                .asFile.absolutePath,
        ).get()

dependencyCheck {
    formats = listOf("HTML", "JSON", "SARIF")
    outputDirectory = rootProject.layout.projectDirectory.dir("reports")
    suppressionFiles =
        listOf(
            rootProject.layout.projectDirectory
                .file("config/dependency-check/suppressions.xml")
                .asFile.absolutePath,
        )
    failBuildOnUnusedSuppressionRule = true
    data {
        directory = dependencyCheckDataDirectory
    }
    autoUpdate =
        providers
            .environmentVariable("DEPENDENCY_CHECK_AUTO_UPDATE")
            .map { it.equals("true", ignoreCase = true) || it == "1" || it.equals("yes", ignoreCase = true) }
            .getOrElse(true)
    failBuildOnCVSS =
        providers
            .environmentVariable("DEPENDENCY_CHECK_FAIL_BUILD_ON_CVSS")
            .map { it.toFloatOrNull() ?: 7f }
            .getOrElse(7f)
    scanConfigurations = listOf("debugRuntimeClasspath", "releaseRuntimeClasspath")
    skipTestGroups = true
    analyzers {
        ossIndex {
            enabled = false
        }
    }
    nvd {
        providers
            .environmentVariable("NVD_API_KEY")
            .orNull
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { apiKey = it }
        providers
            .environmentVariable("NVD_API_DELAY_MS")
            .orNull
            ?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?.let { delay = it }
        providers
            .environmentVariable("NVD_API_MAX_RETRY_COUNT")
            .orNull
            ?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?.let { maxRetryCount = it }
    }
}

// Plugin 13.0.0: DataExtension asettaa hakemiston jo konstruktorissaan set()-kutsulla, joten
// ConfiguredTaskin convention(defaults.data.directory) ei pure eikä yllä oleva data.directory
// mene perille — tietokanta päätyisi polkuun $GRADLE_USER_HOME/dependency-check-data/11.0.
// Asetetaan sama polku suoraan taskeille. Korjattu upstreamissa, poistettavissa kun julkaistaan.
tasks.withType<org.owasp.dependencycheck.gradle.tasks.ConfiguredTask>().configureEach {
    data.directory.set(dependencyCheckDataDirectory)
}

dependencies {
    detektPlugins(libs.compose.rules.detekt)
    ktlintRuleset(libs.compose.rules.ktlint)
    lintChecks(libs.android.security.lints)

    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)

    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
