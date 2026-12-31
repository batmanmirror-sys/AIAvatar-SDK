plugins {
    id("maven-publish")
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.neethu.corelib"
    compileSdk = 36

    defaultConfig {
        minSdk = 29

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
        externalNativeBuild {
            cmake {
                cppFlags("")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    externalNativeBuild {
        cmake {
            path("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    api(libs.androidx.lifecycle.runtime.ktx)
    api(libs.kotlinx.coroutines.core)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("com.google.android.filament:filament-android:1.68.3")
    implementation("com.google.android.filament:gltfio-android:1.68.3")
    implementation("com.google.android.filament:filament-utils-android:1.68.3")
    implementation("com.google.android.filament:filamat-android:1.68.3")
    implementation("com.google.code.gson:gson:2.10.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

android {
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

afterEvaluate {
    publishing {
        repositories {
            maven { name = "local"; url = uri(rootProject.layout.buildDirectory.dir("sdk-maven")) }
        }
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = property("SDK_GROUP") as String
                artifactId = "corelib"
                version = System.getenv("VERSION") ?: (property("SDK_VERSION") as String)
                pom {
                    name.set("AIAvatar corelib")
                    description.set("Filament PBR rendering core of the AIAvatar SDK")
                    url.set(property("SDK_URL") as String)
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                            distribution.set("repo")
                        }
                    }
                    developers {
                        developer {
                            id.set("hufeiya")
                            name.set("NeetHu")
                            url.set("https://github.com/hufeiya")
                        }
                    }
                    scm {
                        url.set(property("SDK_URL") as String)
                        connection.set("scm:git:git@github.com:hufeiya/AIAvatar-SDK.git")
                        developerConnection.set("scm:git:git@github.com:hufeiya/AIAvatar-SDK.git")
                    }
                }
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
