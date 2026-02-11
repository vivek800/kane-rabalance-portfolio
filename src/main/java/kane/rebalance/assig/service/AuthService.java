package kane.rebalance.assig.service;

import kane.rebalance.assig.entity.User;
import kane.rebalance.assig.record.LoginRequest;
import kane.rebalance.assig.record.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);

	void logout(String authHeader);
}