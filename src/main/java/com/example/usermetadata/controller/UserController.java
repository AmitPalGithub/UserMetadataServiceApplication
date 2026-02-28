package com.example.usermetadata.controller;

import com.example.usermetadata.UserService.UserService;
import com.example.usermetadata.dto.UserRequest;
import com.example.usermetadata.dto.UserResponse;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.slf4j.MDC;
import java.util.UUID;


@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final MeterRegistry  meterRegistry;

    private Counter totalRequestsCounter;
    private Counter successCounter;
    private Counter failureCounter;
    private Timer requestLatencyTimer;

    public UserController(UserService userService, MeterRegistry meterRegistry) {
        this.userService = userService;
        this.meterRegistry = meterRegistry;
        this.totalRequestsCounter = Counter.builder("total_requests")
                .description("Total number of requests")
                .register(meterRegistry);
        this.successCounter = Counter.builder("success_count")
                .description("Number of successful requests")
                .register(meterRegistry);
        this.failureCounter = Counter.builder("failure_count")
                .description("Number of failure requests")
                .register(meterRegistry);
        this.requestLatencyTimer = Timer.builder("request_latency_ms")
                .description("Request latency in milliseconds")
                .register(meterRegistry);
    }


    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request,
                                                   @RequestHeader(value = "Idempotency-key", required = false) String idempotencyKey) {

        String requestId = MDC.get("requestId") != null ? MDC.get("requestId") : UUID.randomUUID().toString();
        String effectiveIdempotencyKey = idempotencyKey != null ? idempotencyKey : requestId;

        log.info("POST /user - Request ID: {}, Idempotency-key: {} ", requestId, effectiveIdempotencyKey);

        totalRequestsCounter.increment();

        long startTime = System.currentTimeMillis();
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            UserResponse response = userService.createUser(request, effectiveIdempotencyKey);
            sample.stop(requestLatencyTimer);
            successCounter.increment();
            long latency = System.currentTimeMillis() - startTime;
            log.info("POST /user - Request ID: {} - Success - User created: {} - Latency: {}ms",
                    requestId, response.getUserId(), latency);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        catch (Exception e){
            sample.stop(requestLatencyTimer);
            failureCounter.increment();
            long latency = System.currentTimeMillis() - startTime;
            log.error("POST /user - Request ID: {} - Error: {} - Latency: {}ms",
                    requestId, e.getMessage(), latency);
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) {
        String requestId = MDC.get("requestId") != null ? MDC.get("requestId") : UUID.randomUUID().toString();

        log.info("GET /user/{} - Request ID: {}", id, requestId);

        totalRequestsCounter.increment();

        long startTime = System.currentTimeMillis();
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            UserResponse response = userService.getUserById(id);
            sample.stop(requestLatencyTimer);
            successCounter.increment();
            long latency = System.currentTimeMillis() - startTime;
            log.info("GET /user/{} - Request ID: {} - Success - Latency: {}ms", id, requestId, latency);
            return ResponseEntity.ok(response);
        }catch (Exception e){
            sample.stop(requestLatencyTimer);
            failureCounter.increment();
            long latency = System.currentTimeMillis() - startTime;
            log.error("GET /user/{} - Request Id: {} - Error: {} - Latency: {}ms",
                    id, requestId, e.getMessage(), latency);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }


}
