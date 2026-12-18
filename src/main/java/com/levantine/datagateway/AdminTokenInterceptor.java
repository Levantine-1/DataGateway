package com.levantine.datagateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Guards token management (/generateToken, /listTokens). The caller must send
// the deployment's admin secret in X-Admin-Token. The secret comes from the
// DATAGATEWAY_ADMIN_TOKEN environment variable (Ansible generates it, keeps it
// in Vault and sets it on the pod). If it isn't set, these endpoints refuse
// everyone rather than falling back to open.
@Component
public class AdminTokenInterceptor implements HandlerInterceptor {

    @Value("${DATAGATEWAY_ADMIN_TOKEN:}")
    private String adminToken;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (adminToken == null || adminToken.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Token management is disabled: no admin token configured");
        }

        String supplied = request.getHeader("X-Admin-Token");
        if (supplied == null || !MessageDigest.isEqual(
                supplied.getBytes(StandardCharsets.UTF_8), adminToken.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid admin token");
        }
        return true;
    }
}
