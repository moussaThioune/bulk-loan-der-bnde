package com.galsendevs.bulkservice.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class FichierParamProvider {
    public Map<String, String> getColumnMap(String modelCode) {
        // TODO remplacer par lecture DB via FichierParamRepository
        Map<String, String> map = new LinkedHashMap<>();
        map.put("A", "AGENCE_CLIENT");
        map.put("B", "CODE_CLIENT");
        map.put("C", "INTITULE_CLIENT");
        map.put("D", "NUMERO_COMPTE");
        map.put("E", "DEVISE");
        map.put("F", "TYPE_CREDIT");
        map.put("G", "MONTANT_CREDIT");
        return map;
    }

    public int getStartRow(String modelCode) {
        return 1;
    }
}
