package kane.rebalance.assig.controller;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.record.CreateUserRequest;
import kane.rebalance.assig.record.UpdateUserRequest;
import kane.rebalance.assig.service.UserService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public UserController(UserService userService,
                          CorrelationIdSupplier correlationIdSupplier) {
        this.userService = userService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','USER')")
    public ResponseEntity<ApiResponse<Void>> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        ResponseCode.USER_CREATED.name(),
                        "User created successfully",
                        null,
                        traceId()
                ));
    }

     
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<ApiResponse<Object>> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.USER_DETAIL.name(),
                        "User fetched successfully",
                        userService.getUserById(id),
                        traceId()
                )
        );
    }

    
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<List<?>>> getAllUsers() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.USER_LIST.name(),
                        "Users fetched successfully",
                        userService.getAllUsers(),
                        traceId()
                )
        );
    }

    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Void>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request
    ) {
        userService.updateUser(id, request);
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.USER_UPDATED.name(),
                        "User updated successfully",
                        null,
                        traceId()
                )
        );
    }

    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id
    ) {
        userService.deleteUser(id);
        
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.USER_DELETED.name(),
                        "User deleted successfully",
                        null,
                        traceId()
                )
        );
    }
}
