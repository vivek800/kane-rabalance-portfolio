package kane.rebalance.assig.record;

public record LoginResponse(
        Long id,
        String email,
        String role,
        String token
) {}
