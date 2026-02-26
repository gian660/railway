package com.unir.relatos.bookscatalogue.service;

import com.unir.relatos.bookscatalogue.dto.LoginRequest;
import com.unir.relatos.bookscatalogue.dto.LoginResponse;
import com.unir.relatos.bookscatalogue.dto.RegisterRequest;
import com.unir.relatos.bookscatalogue.dto.UserResponse;
import com.unir.relatos.bookscatalogue.exception.EmailAlreadyExistsException;
import com.unir.relatos.bookscatalogue.exception.InvalidCredentialsException;
import com.unir.relatos.bookscatalogue.exception.UserDisabledException;
import com.unir.relatos.bookscatalogue.model.User;
import com.unir.relatos.bookscatalogue.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setEnabled(true);
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UserDisabledException(user.getEmail());
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(user.getId(), user.getEmail(), user.getFullName(), "Login successful");
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
}
