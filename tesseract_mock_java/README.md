# tesseract_mock_java

Java command-line mock for Tesseract-compatible OCR tests.

It accepts the same minimal CLI shape BusyBee uses for synchronous OCR:

```powershell
.\gradlew.bat installDist
.\build\install\tesseract_mock_java\bin\tesseract_mock_java.bat image.png stdout -l eng --psm 3
```

The mock does not perform OCR. It chooses one of five hardcoded outputs based on the input file size, requested language, and page segmentation mode. This keeps local development deterministic enough for integration testing while avoiding a native Tesseract build.

Do not use this in production. Point BusyBee at the real Tesseract executable instead.
