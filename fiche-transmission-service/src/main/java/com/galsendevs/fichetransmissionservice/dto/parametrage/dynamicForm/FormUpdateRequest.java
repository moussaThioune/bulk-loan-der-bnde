package com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm;

public record FormUpdateRequest(
        String name,
        String description,
        String module,
        String schemaJson,
        String uiJson,
        String status // DRAFT/ACTIVE/RETIRED (optionnel)
) {
}
