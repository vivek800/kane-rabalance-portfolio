package kane.rebalance.assig.record;

public record CreateUserRequest(
        String email,
        String password,
        String role,
        String status
) {}
