package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.ParametreContextDTO;
import com.galsendevs.fichetransmissionservice.dto.parametrage.ParametreGeneralDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.ParametreGeneral;
import com.galsendevs.fichetransmissionservice.enums.Constantes;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.ParametreGeneralRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParametreGeneralService {

    private final ParametreGeneralRepository repository;

    public List<ParametreContextDTO> getParametresGroupedByContext() {

        List<ParametreGeneral> params = repository.findAll();

        Map<String, List<ParametreGeneral>> grouped = params.stream().collect(Collectors.groupingBy(ParametreGeneral::getContext));

        return grouped.entrySet().stream()
                .map(entry -> ParametreContextDTO.builder()
                        .context(entry.getKey())
                        .parametres(
                                entry.getValue().stream()
                                        .map(this::toDto)
                                        .toList()
                        )
                        .build())
                .toList();
    }

    private ParametreGeneralDTO toDto(ParametreGeneral entity) {
        return ParametreGeneralDTO.builder()
                .code(entity.getCode())
                .description(entity.getDescription())
                .valeur(entity.getValeur())
                .type(entity.getType())
                .build();
    }

    public ParametreGeneralDTO updateValue(String code, String valeur) {
        ParametreGeneral param = repository.findById(code).orElseThrow(() -> new RuntimeException("Paramètre introuvable : " + code));

        //Valider la valeur selon le type du paramètre
        switch (param.getType()) {
            case Constantes.TYPE_BOOLEAN:
                Boolean.parseBoolean(valeur);
                break;
            case Constantes.TYPE_INTEGER:
                Integer.parseInt(valeur);
                break;
            case Constantes.TYPE_DECIMAL:
                new BigDecimal(valeur);
                break;
        }

        param.setValeur(valeur);
        repository.save(param);

        return ParametreGeneralDTO.builder()
                .code(param.getCode())
                .description(param.getDescription())
                .valeur(param.getValeur())
                .type(param.getType())
                .build();
    }

    /**
     * Exemple d'utilisation: Boolean actif = parametreGeneralService.getValue("ENVOI_DES_FICHES_TRANSMISSION", false, Boolean.class);
     * @param code
     * @param clazz
     * @return
     * @param <T>
     */
    public <T> T getValue(String code, Boolean required, Class<T> clazz) {

        ParametreGeneral param = repository.findById(code).orElseThrow(() -> new RuntimeException("Paramètre introuvable : " + code));
        if(param == null && required) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La valuer du paramètre avec le code " + code + " n'est pas renseigné");
        }

        String valeur = param.getValeur();

        if (valeur == null) {
            return null;
        }

        Object result = switch (param.getType()) {

            case Constantes.TYPE_BOOLEAN -> Boolean.parseBoolean(valeur);

            case Constantes.TYPE_INTEGER -> Integer.parseInt(valeur);

            case Constantes.TYPE_DECIMAL ->new BigDecimal(valeur);

            case Constantes.TYPE_STRING -> valeur;

            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Type non supporté");
        };

        return clazz.cast(result);
    }

}
