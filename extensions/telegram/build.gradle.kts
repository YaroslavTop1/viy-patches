extension {
    name = "extensions/telegram.mpe"
}

android {
    namespace = "app.viy.extension.telegram"
}

dependencies {
    // Оголошення класів Telegram потрібні лише для компіляції.
    // Справжні класи вже є в застосунку, тому в бандл заглушки не потрапляють.
    compileOnly(project(":extensions:telegram:stub"))

    testImplementation(project(":extensions:telegram:stub"))
    testImplementation(libs.junit)
}

android.testOptions.unitTests.isReturnDefaultValues = true
