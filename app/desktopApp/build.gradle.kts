plugins {
    alias(libs.plugins.kotlinJvm)
    application
}

dependencies {
    implementation(project(":app:sharedLogic"))
}

application {
    mainClass.set("com.example.player.MainKt")
}
