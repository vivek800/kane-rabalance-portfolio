package kane.rebalance.assig.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kane.rebalance.assig.entity.User;

public interface UserRepository extends JpaRepository<User,Long>{

	Optional<User> findByEmail(String email);

 	
}
