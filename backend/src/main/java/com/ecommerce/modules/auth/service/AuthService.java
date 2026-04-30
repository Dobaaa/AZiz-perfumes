package com.ecommerce.modules.auth.service;

import com.ecommerce.modules.auth.dto.AuthResponse;
import com.ecommerce.modules.auth.dto.LoginRequest;
import com.ecommerce.modules.auth.dto.RefreshTokenRequest;
import com.ecommerce.modules.auth.dto.RegisterRequest;
import com.ecommerce.modules.auth.dto.UserProfileResponse;
import com.ecommerce.modules.auth.entity.User;
import com.ecommerce.modules.auth.entity.UserRole;
import com.ecommerce.modules.auth.repository.UserRepository;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.redis.core.StringRedisTemplate;

@Service
public class AuthService implements UserDetailsService {
    private static final String REDIS_REFRESH_PREFIX = "auth:refresh:";
    private static final String REDIS_BLACKLIST_PREFIX = "auth:blacklist:";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final StringRedisTemplate stringRedisTemplate;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            StringRedisTemplate stringRedisTemplate
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "هذا البريد الإلكتروني مستخدم بالفعل");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(UserRole.CUSTOMER);
        user.setActive(true);
        userRepository.save(user);

        return issueTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "بيانات تسجيل الدخول غير صحيحة"));
        return issueTokens(user);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "المستخدم غير موجود"));

        String redisKey = REDIS_REFRESH_PREFIX + user.getId();
        String storedToken = stringRedisTemplate.opsForValue().get(redisKey);
        if (storedToken == null || !storedToken.equals(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token غير صالح");
        }
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token منتهي أو غير صالح");
        }

        return issueTokens(user);
    }

    public void logout(String accessToken, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof User user) {
            stringRedisTemplate.delete(REDIS_REFRESH_PREFIX + user.getId());
        }

        long ttl = Math.max(1L, jwtService.extractClaim(accessToken, claims ->
                claims.getExpiration().getTime() - System.currentTimeMillis()));
        stringRedisTemplate.opsForValue().set(
                REDIS_BLACKLIST_PREFIX + accessToken,
                "1",
                Duration.ofMillis(ttl)
        );
    }

    public boolean isAccessTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(REDIS_BLACKLIST_PREFIX + token));
    }

    public UserProfileResponse me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "غير مصرح");
        }
        return new UserProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("المستخدم غير موجود"));
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user, user.getId(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user, user.getId());

        stringRedisTemplate.opsForValue().set(
                REDIS_REFRESH_PREFIX + user.getId(),
                refreshToken,
                Duration.ofMillis(jwtService.getRefreshTokenExpiryMs())
        );

        return new AuthResponse(accessToken, refreshToken, "Bearer", jwtService.getAccessTokenExpiryMs() / 1000);
    }
}
