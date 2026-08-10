package user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import user.dto.LoginRequest;
import user.dto.LoginResponse;
import user.dto.RegisterRequest;
import user.dto.UserResponse;
import user.entity.User;
import user.repository.UserRepository;
import user.security.JwtUtil;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	// User Registration Service
	   @Transactional
	    public UserResponse register(RegisterRequest request) {
	        log.info("Registering new user with email: {}", request.getEmail());

	        // Check for duplicate email
	        if (userRepository.existsByEmail(request.getEmail())) {
	            throw new BusinessException(
	                    "Email already registered: " + request.getEmail());
	        }

	        // Build user entity with BCrypt-hashed password
	        User user = User.builder()
	                .name(request.getName())
	                .email(request.getEmail())
	                .password(passwordEncoder.encode(request.getPassword()))
	                .build();

	        User saved = userRepository.save(user);
	        log.info("User registered with id: {}", saved.getId());

	        return UserResponse.builder()
	                .id(saved.getId())
	                .name(saved.getName())
	                .email(saved.getEmail())
	                .role(saved.getRole().name())
	                .createdAt(saved.getCreatedAt())
	                .build();
	    }
	

	// User Login Service
	   @Transactional(readOnly = true)
	    public LoginResponse login(LoginRequest request) {
	        log.info("Login attempt for email: {}", request.getEmail());

	        // Find user by email
	        User user = userRepository.findByEmail(request.getEmail())
	                .orElseThrow(() -> new BusinessException(
	                        "Invalid email or password"));

	        // Verify password: BCrypt.compare never throws, returns boolean
	        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	            throw new BusinessException("Invalid email or password");
	        }

	        // Generate JWT
	        String token = jwtUtil.generateToken(
	                user.getId(), user.getEmail(), user.getRole().name());

	        log.info("Login successful for user: {}", user.getEmail());

	        return LoginResponse.builder()
	                .token(token)
	                .tokenType("Bearer")
	                .expiresInMs(86400000L)          // 24 hours
	                .user(UserResponse.builder()
	                        .id(user.getId())
	                        .name(user.getName())
	                        .email(user.getEmail())
	                        .role(user.getRole().name())
	                        .createdAt(user.getCreatedAt())
	                        .build())
	                .build();
	    }
}
