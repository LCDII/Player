plugins {
    alias(libs.plugins.kotlinJvm)
    application
}

dependencies {
    implementation(project(":app:sharedLogic"))
    implementation(libs.kotlinx.coroutines.core)
}

application {
    mainClass.set("com.example.player.MainKt")
}
