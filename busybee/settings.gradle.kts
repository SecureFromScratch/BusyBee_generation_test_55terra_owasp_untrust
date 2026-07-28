rootProject.name = "busybee"

pluginManagement {
    includeBuild("../BuildGates")
}

includeBuild("../ValueDescriptors")
includeBuild("../BuildGates")
includeBuild("../vv")
includeBuild("../saferprocess")
includeBuild("../tesseract_mock_java")
