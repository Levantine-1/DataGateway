package com.levantine.datagateway;

import com.levantine.datagateway.PerconaCluster.TokenRepository;
import com.levantine.datagateway.PerconaCluster.TokenRequest;
import com.levantine.datagateway.PerconaCluster.auth_token;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.NoSuchAlgorithmException;
import java.util.Date;

// Token management. Every route here sits behind AdminTokenInterceptor
// (see WebConfig): callers need the X-Admin-Token secret.
@RestController
public class TokenAdminController {
    private static final Logger logger = LoggerFactory.getLogger(TokenAdminController.class);

    @Autowired
    private TokenRepository tokenRepository;

    // Issues a new random client token and returns it. This is the only time
    // the token is ever visible; only its hash is stored. The request's
    // "email" is kept as a label saying who the token is for.
    @PostMapping("/generateToken")
    public String generateToken(@RequestBody TokenRequest request) throws NoSuchAlgorithmException {
        String token = auth_token.generateToken();
        auth_token authToken = new auth_token();
        authToken.setTokenHash(token);
        authToken.setLabel(request.getEmail());
        authToken.setCreatedDate(new Date());
        authToken.setLastAccessed(new Date());
        tokenRepository.save(authToken);
        logger.info("Issued token id={} for {}", authToken.getId(), request.getEmail());
        return token;
    }

    // Lists issued tokens: id, label and dates (hashes are never returned).
    @GetMapping("/listTokens")
    public Iterable<auth_token> listTokens() {
        return tokenRepository.findAll();
    }
}
