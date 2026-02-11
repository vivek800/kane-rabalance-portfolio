package kane.rebalance.assig.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.record.LoginRequest;
import kane.rebalance.assig.record.LoginResponse;
import kane.rebalance.assig.service.AuthService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public AuthController(AuthService authService , CorrelationIdSupplier correlationIdSupplier) {
        this.authService = authService;
        this.correlationIdSupplier =correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(
            ApiResponse.success(
                ResponseCode.LOGIN_SUCCESS.name(),
                "Login successful",
                response,
                traceId()
            )
        );
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {

        authService.logout(authHeader);

        return ResponseEntity.ok(
            ApiResponse.success(
                ResponseCode.LOGOUT_SUCCESS.name(),
                "Logout successful",
                null,
                traceId()
            )
        );
    }


}
