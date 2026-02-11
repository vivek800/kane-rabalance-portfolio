package kane.rebalance.assig.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.EmployeeRequest;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.entity.Employee;
import kane.rebalance.assig.service.EmployeeService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public EmployeeController(EmployeeService employeeService,
                              CorrelationIdSupplier correlationIdSupplier) {
        this.employeeService = employeeService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    
    @PostMapping
    public ResponseEntity<ApiResponse<Employee>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        Employee employee = employeeService.create(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_CREATED.name(),
                        "Employee created successfully",
                        employee,
                        traceId()
                )
        );
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<Employee>>> createEmployees(
            @Valid @RequestBody List<EmployeeRequest> requests) {

        List<Employee> employees = employeeService.createAll(requests);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_CREATED.name(),
                        "Employees created successfully",
                        employees,
                        traceId()
                )
        );
    }
 
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeById(
            @PathVariable Long id) {

        Employee employee = employeeService.getEmployeeById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_FETCHED.name(),
                        "Employee fetched successfully",
                        employee,
                        traceId()
                )
        );
    }

    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Employee>>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        Page<Employee> employees = employeeService.getAllEmployee(page, size, search);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_LIST.name(),
                        "Employees fetched successfully",
                        employees,
                        traceId()
                )
        );
    }




     
    
     
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Long id) {

        employeeService.delete(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_DELETED.name(),
                        "Employee deleted successfully",
                        null,
                        traceId()
                )
        );
    }
    
    @DeleteMapping("/range")
    public ResponseEntity<ApiResponse<String>> deleteEmployeesInRange(
            @RequestParam Long startId,
            @RequestParam Long endId) {

        int deletedCount = employeeService.deleteEmployeesInRange(startId, endId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.EMP_DELETED.name(),
                        "Deleted " + deletedCount + " employees successfully",
                        null,
                        traceId()
                )
        );
    }

}
