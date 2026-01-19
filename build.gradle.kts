// 顶级构建文件，可以在此处添加适用于所有子项目/模块的配置选项
plugins {
    // Android应用程序插件，应用为false表示不在此处应用，而是在子模块中应用
    alias(libs.plugins.android.application) apply false
    // Kotlin Android插件，应用为false表示不在此处应用，而是在子模块中应用
    alias(libs.plugins.kotlin.android) apply false
}