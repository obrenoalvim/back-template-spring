package com.example.backtemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.backtemplate.auth.dto.RegisterRequest;
import com.example.backtemplate.common.ApiException;
import com.example.backtemplate.email.EmailService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private EmailService emailService;

  @Test
  void registerReportsConflictWhenAnotherRegistrationTakesTheEmailFirst() {
    var authService =
        new AuthService(userRepository, new PasswordService(), emailService, null, null, null);
    when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class)))
        .thenThrow(new DataIntegrityViolationException("duplicate key"));

    assertThatThrownBy(
            () -> authService.register(new RegisterRequest("a@example.com", "password123")))
        .isInstanceOfSatisfying(
            ApiException.class, ex -> assertThat(ex.getStatus().value()).isEqualTo(409));
    verifyNoInteractions(emailService);
  }
}
