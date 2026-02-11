package kane.rebalance.assig.repository;

 import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;
import kane.rebalance.assig.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee ,Long>{
	@Query(
	        value = """
	            SELECT * 
	            FROM employee 
	            WHERE (:search IS NULL 
	                   OR LOWER(name) LIKE LOWER(CONCAT('%', :search, '%'))
	                   OR LOWER(email) LIKE LOWER(CONCAT('%', :search, '%')))
	            """,
	        countQuery = """
	            SELECT COUNT(*) 
	            FROM employee 
	            WHERE (:search IS NULL 
	                   OR LOWER(name) LIKE LOWER(CONCAT('%', :search, '%'))
	                   OR LOWER(email) LIKE LOWER(CONCAT('%', :search, '%')))
	            """,
	        nativeQuery = true
	    )
	    Page<Employee> searchEmployees(@Param("search") String search, Pageable pageable);
	
	@Modifying
    @Transactional
    @Query(value = "DELETE FROM employee WHERE id BETWEEN :startId AND :endId", nativeQuery = true)
    int deleteByIdRange(@Param("startId") Long startId,
                        @Param("endId") Long endId);
}
