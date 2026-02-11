package kane.rebalance.assig.dto;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    BUSINESS_RULE_VIOLATION(
            "BUSINESS_RULE_VIOLATION",
            "Business rule violation",
            HttpStatus.UNPROCESSABLE_ENTITY
    ),
    
    NOT_FOUND(
            "RESOURCE_NOT_FOUND",
            
            "Requested resource was not found",
            HttpStatus.NOT_FOUND
        ),


    VALIDATION_FAILED(
            "VALIDATION_FAILED",
            "Request validation failed",
            HttpStatus.BAD_REQUEST
    ),
    MARKET_PRICE_NOT_FOUND(
    	    "MARKET_PRICE_NOT_FOUND",
    	    "Market price not available",
    	    HttpStatus.NOT_FOUND
    	),

    PORTFOLIO_ALREADY_EXISTS(
            "PORTFOLIO_ALREADY_EXISTS",
            "Portfolio already exists",
            HttpStatus.CONFLICT
    ),
    PORTFOLIO_NOT_FOUND(
            "PORTFOLIO_NOT_FOUND",
            "Portfolio not found",
            HttpStatus.NOT_FOUND
    ),
    ASSET_ALREADY_EXISTS(
            "ASSET_ALREADY_EXISTS",
            "Asset already exists",
            HttpStatus.CONFLICT
    ),

    ASSET_NOT_FOUND(
            "ASSET_NOT_FOUND",
            "Asset not found",
            HttpStatus.NOT_FOUND
    ),

    INSUFFICIENT_FUNDS(
            "INSUFFICIENT_FUNDS",
            "Insufficient funds for rebalance",
            HttpStatus.UNPROCESSABLE_ENTITY
    ),

    INTERNAL_ERROR(
    		
            "INTERNAL_ERROR",
            "An unexpected error occurred",
            HttpStatus.INTERNAL_SERVER_ERROR
    ),
    
 Agent_Not_Found(
    		
		 "AGENT_NOT_FOUND",
         "AGENT not found",
         HttpStatus.NOT_FOUND
    )
    ,
    
    
    
    
    
    ;
	

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }

    public String code() {
        return code;
    }

    public String defaultMessage() {
        return defaultMessage;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
