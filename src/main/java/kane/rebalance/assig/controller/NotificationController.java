package kane.rebalance.assig.controller;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.NotificationRequest;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.service.NotificationService;
import kane.rebalance.assig.support.CorrelationIdSupplier;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.validation.Valid;


@Slf4j
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final NotificationService notificationService;
    private final CorrelationIdSupplier correlationIdSupplier;
    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
    
    public NotificationController(
            NotificationService notificationService,
            CorrelationIdSupplier correlationIdSupplier
    ) {
        this.notificationService = notificationService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<Void>> sendNotification(
    		@Valid @RequestBody NotificationRequest request
    ) {
    	  log.info("Received notification request. type={}, email={}",
                  request.getType(), request.getEmail());
        notificationService.send(
                request.getType(),
                request.getEmail(),
                request.getMessage()
        );
      
        log.info("Notification request accepted for email={}",
                request.getEmail());
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.NOTIFICATION_SENT.name(),
                        "Notification sent successfully",
                        null,
                        traceId()
                )
        );
    }
}
