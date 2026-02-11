package kane.rebalance.assig.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.entity.Department;
import kane.rebalance.assig.service.DepartmentsService;
import kane.rebalance.assig.support.CorrelationIdSupplier;
 

@RestController
@RequestMapping("/departments")

public class DepartmentController {

	
	private final  DepartmentsService departmentService;
	
	 private final CorrelationIdSupplier correlationIdSupplier;
	public DepartmentController(DepartmentsService departmentService ,CorrelationIdSupplier correlationIdSupplier)
	{
		this.departmentService = departmentService;
		this.correlationIdSupplier =correlationIdSupplier;
		

	}
	 private String traceId() {
	        return correlationIdSupplier.get();
	    }

	
	 @GetMapping
	 public	ResponseEntity<ApiResponse<List<Department>>> getAllDepartment()
	 {
		
		 List<Department> getAllDepartment = departmentService.getAllDept();
		 
		 
		return ResponseEntity.ok(ApiResponse.success(ResponseCode.DEP_LIST.name(),
                        "Departments fetched successfully",
                        getAllDepartment,
                        traceId()));
		 
	 }


	 
}
