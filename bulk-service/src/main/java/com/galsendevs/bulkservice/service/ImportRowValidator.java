package com.galsendevs.bulkservice.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ImportRowValidator {
    public List<String> validate(Map<String, Object> row) {
        List<String> errors = new ArrayList<>();
        if (isBlank(row.get("CODE_CLIENT"))) errors.add("CODE_CLIENT obligatoire");
        if (isBlank(row.get("NUMERO_COMPTE"))) errors.add("NUMERO_COMPTE obligatoire");
        return errors;
    }

    private boolean isBlank(Object value) {
        return value == null || value.toString().isBlank();
    }
}
