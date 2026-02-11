package kane.rebalance.assig.service;

import java.util.List;

import kane.rebalance.assig.dto.UserDTO;
import kane.rebalance.assig.entity.User;
import kane.rebalance.assig.record.CreateUserRequest;
import kane.rebalance.assig.record.UpdateUserRequest;

public interface UserService {
    User createUser(CreateUserRequest request);
    User getUserById(Long id);
    List<User> getAllUsers();
    User updateUser(Long id, UpdateUserRequest request);
    void deleteUser(Long id);
}
