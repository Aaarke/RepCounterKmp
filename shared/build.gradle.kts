import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    id("com.android.library")
    kotlin("multiplatform")
}

android {
    namespace = "com.example.repcounter.shared"
    compileSdk = 34

    defaultConfig {
        minSdk = 26
    }
}

kotlin {
    val xcf = XCFramework("shared")

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_1_8)
        }
    }

    // iOS Targets
    iosArm64 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }

    // watchOS Targets - defining all for physical device support
    watchosArm32 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }
    watchosArm64 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }
    watchosDeviceArm64 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }
    watchosSimulatorArm64 {
        binaries.framework {
            baseName = "shared"
            xcf.add(this)
        }
    }

    sourceSets {
        val commonMain by getting
    }
}
