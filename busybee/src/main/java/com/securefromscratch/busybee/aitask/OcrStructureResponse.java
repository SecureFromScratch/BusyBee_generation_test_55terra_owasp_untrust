package com.securefromscratch.busybee.aitask;

import java.util.List;

public record OcrStructureResponse(String title, String description, List<String> responsibilityOf) {
}
