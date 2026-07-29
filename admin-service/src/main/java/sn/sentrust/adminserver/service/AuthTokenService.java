package sn.sentrust.adminserver.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sn.sentrust.adminserver.entities.AuthToken;
import sn.sentrust.adminserver.repository.AuthTokenRepository;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthTokenService {
    private final AuthTokenRepository authTokenRepository;

    public AuthToken generateAndSaveToken(String customerCode, long expiresInSeconds) {
        String token = UUID.randomUUID().toString();
        Date expirationDate = new Date(System.currentTimeMillis() + expiresInSeconds * 1000);

        Optional<AuthToken> authTokenOp = authTokenRepository.findByCustomerCode(customerCode);
        AuthToken authToken;
        if(authTokenOp.isPresent()){
            authToken = authTokenOp.get();
            authToken.setCustomerCode(customerCode);
            authToken.setToken(token);
            authToken.setExpirationDate(expirationDate);
        }
        else {
            authToken = new AuthToken();
            authToken.setCustomerCode(customerCode);
            authToken.setToken(token);
            authToken.setExpirationDate(expirationDate);
        }

        return authTokenRepository.save(authToken);
    }

    public Optional<AuthToken> getTokenByCustomerCode(String customerCode) {
        return authTokenRepository.findByCustomerCode(customerCode);
    }

    public boolean isTokenExpired(AuthToken authToken) {
        return authToken.getExpirationDate().before(new Date());
    }
}
