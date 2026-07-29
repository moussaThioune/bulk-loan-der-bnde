package com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm;

public record FormCreateRequest(
        String formCode,
        String version,
        String name,
        String description,
        String module,
        String schemaJson,
        String uiJson
) {
}
