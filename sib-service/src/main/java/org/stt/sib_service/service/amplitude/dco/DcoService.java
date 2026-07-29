package org.stt.sib_service.service.amplitude.dco;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.stt.sib_service.client.AmplitudeFeignClient;
import org.stt.sib_service.dto.amplitude.dco.DcoRequestDTO;
import org.stt.sib_service.dto.amplitude.dco.DcoResponseDTO;


@Slf4j
@Service
@RequiredArgsConstructor
public class DcoService {

    private final AmplitudeFeignClient amplitudeFeignClient;


    public DcoResponseDTO getDco(DcoRequestDTO request, String token) {
        log.info("[DcoService] Appel Feign DCO");
        DcoResponseDTO response = (DcoResponseDTO) amplitudeFeignClient.getDco("Bearer " + token, request);
        log.info("[DcoService] Réponse reçue : {}", response);
        return response;
    }
}