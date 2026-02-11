package kane.rebalance.assig.service;

import java.util.List;

import org.springframework.data.domain.Page;

import jakarta.validation.Valid;
import kane.rebalance.assig.dto.EmployeeRequest;
import kane.rebalance.assig.entity.Employee;
 
public interface EmployeeService {

    Employee create(EmployeeRequest request);

    Employee getEmployeeById(Long id);

    Page<Employee> getAllEmployee(int page,int size ,String search);
    int deleteEmployeesInRange(Long startId, Long endId);
    
    void delete(Long id);

	List<Employee> createAll(@Valid List<EmployeeRequest> requests);
}
