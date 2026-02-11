package kane.rebalance.assig.service;

import java.util.List;

import kane.rebalance.assig.entity.Department;

public interface DepartmentsService {

	List<Department> getAllDept();
	
	Department create(Department d);
	
	Department update(Department d , Long id);
	void delete(Long id);
	
	
}
