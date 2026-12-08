package kz.careerboost.service;

import kz.careerboost.dto.AuthResponse;
import kz.careerboost.dto.LoginRequest;
import kz.careerboost.dto.RegisterRequest;
import kz.careerboost.exception.ConflictException;
import kz.careerboost.model.AppUser;
import kz.careerboost.model.Role;
import kz.careerboost.repository.UserRepository;
import kz.careerboost.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) throw new ConflictException("Email already registered");
        Role role = request.role() == null ? Role.CANDIDATE : request.role();
        AppUser user = users.save(new AppUser(email, encoder.encode(request.password()), role));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmail(normalize(request.email()))
            .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(AppUser user) {
        return new AuthResponse(jwt.generate(user.getEmail()), user.getEmail(), user.getRole().name());
    }

    private static String normalize(String email) { return email.trim().toLowerCase(); }
}
