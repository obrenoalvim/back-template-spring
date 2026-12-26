package com.example.backtemplate.auth;

import com.example.backtemplate.common.ApiException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

  private static final int MAX_PASSWORD_BYTES = 72;

  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  public String hash(String rawPassword) {
    if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
      throw ApiException.badRequest("Password must have at most 72 bytes");
    }
    return encoder.encode(rawPassword);
  }

  public boolean matches(String rawPassword, String hash) {
    return encoder.matches(rawPassword, hash);
  }
}
