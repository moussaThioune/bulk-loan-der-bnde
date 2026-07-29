package com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm;

public record FormResponseOne(
        String id,
        String formCode,
        String version,
        String name,
        String description,
        String module,
        String status,
        String schemaJson,
        String uiJson
) {
}
