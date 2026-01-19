plugins {
    // 应用Android应用程序插件和Kotlin Android插件
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Android配置块
android {
    // 应用程序的命名空间
    namespace = "com.example.devicecontrol"
    // 编译SDK版本
    compileSdk = 36

    // 默认配置
    defaultConfig {
        // 应用程序ID
        applicationId = "com.example.devicecontrol"
        // 最小SDK版本
        minSdk = 22
        // 目标SDK版本
        targetSdk = 33
        // 版本号
//
        versionCode = 2
        // 版本名称
        versionName = "2.0"

        // 测试仪器运行器
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 配置NDK
        // 在Android开发中，
        // NDK（Native Development Kit）
        // 允许开发者在应用程序中使用C/C++代码。您提到的配置代码：
        ndk {
            // 设置支持的ABI架构
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    // 构建类型配置
    buildTypes {
        // 发布版本配置
        release {
            // 是否启用代码混淆
            isMinifyEnabled = false
            // 混淆规则文件
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // 编译选项
    compileOptions {
        // 源代码兼容性
        sourceCompatibility = JavaVersion.VERSION_11
        // 目标兼容性
        targetCompatibility = JavaVersion.VERSION_11
    }
    
    // Kotlin选项
    kotlinOptions {
        // JVM目标版本
        jvmTarget = "11"
    }
    
    // 配置CMake用于编译C代码
    externalNativeBuild {
        // CMake配置
        cmake {
            // CMakeLists.txt文件路径
            path = File("src/main/cpp/CMakeLists.txt")
            // CMake版本
            version = "3.22.1"
        }
    }
}

// 依赖项配置
dependencies {
    // AndroidX核心KTX库
    implementation(libs.androidx.core.ktx)
    // AndroidX AppCompat库
    implementation(libs.androidx.appcompat)
    // Material Design库
    implementation(libs.material)
    // AndroidX Activity库
    implementation(libs.androidx.activity)
    // AndroidX ConstraintLayout库
    implementation(libs.androidx.constraintlayout)
    // JUnit测试库
    testImplementation(libs.junit)
    // AndroidX JUnit测试库
    androidTestImplementation(libs.androidx.junit)
    // AndroidX Espresso测试库
    androidTestImplementation(libs.androidx.espresso.core)

    // YNLibrary AAR文件依赖
    implementation(files("libs/YNLibrary_v1.13.aar"))
    // Gson库依赖
    implementation(libs.gson)
}