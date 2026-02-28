package com.example.usermetadata.UserService;


import com.example.usermetadata.dto.UserRequest;
import com.example.usermetadata.dto.UserResponse;
import com.example.usermetadata.model.User;
import com.example.usermetadata.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private static final String CIRCUIT_BREAKER_NAME = "databaseCircuitBreaker";
    private static final String RETRY_NAME = "databaseRetry";

    @Retry(name = RETRY_NAME)
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME)
    @Transactional
    public UserResponse createUser(UserRequest request, String idempotencyKey) {
        log.info("Creating user with user: {} and idempotencyKey: {}", request.getUserId(), idempotencyKey);

        if (userRepository.existsByUserId(request.getUserId())) {
            log.info("User with id: {} already exists, returning existing user", request.getUserId());
            User existingUser = userRepository.findByUserId(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User exits check passed but user not found"));
            return mapToResponse(existingUser);
        }

        User user = User.builder()
                .userId(request.getUserId())
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        try {
            User savedUser = userRepository.save(user);
            log.info("User with id: {} created successfully", savedUser.getUserId());
            return mapToResponse(savedUser);
        }
        catch (Exception e){
            log.error("Error creating user with userId: {}", request.getUserId(), e);
            throw new RuntimeException("Error creating user with userId: " + request.getUserId(), e);
        }
    }

    @Retry(name = RETRY_NAME)
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME)
    @Transactional(readOnly = true)
    public UserResponse getUserById(String userId){
        log.info("Retrieving user with userId: {}", userId);
        User user = userRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return mapToResponse(user);
    }

    private UserResponse mapToResponse(User user){
        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
