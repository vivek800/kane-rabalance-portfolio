package kane.rebalance.assig.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import kane.rebalance.assig.dto.EmployeeRequest;
import kane.rebalance.assig.entity.Employee;
import kane.rebalance.assig.repository.EmployeeRepository;
import kane.rebalance.assig.service.EmployeeService;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

     
    @Override
    @CachePut(value = "employees", key = "#result.id")
    public Employee create(EmployeeRequest request) {

        Employee employee = new Employee();
        employee.setEmpName(request.getEmpName());
        employee.setEmpEmail(request.getEmpEmail());
        employee.setEmpAdress(request.getEmpAdress());
        employee.setEmpSalary(request.getEmpSalary());

        return employeeRepository.save(employee);
    }

     
    @Override
    @Cacheable(value = "employees", key = "#id")
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Override
    public List<Employee> createAll(List<EmployeeRequest> requests) {

        List<Employee> employees = new ArrayList<>();

        for (EmployeeRequest request : requests) {
            Employee emp = new Employee();
            emp.setEmpName(request.getEmpName());
            emp.setEmpEmail(request.getEmpEmail());
            emp.setEmpAdress(request.getEmpAdress());
            emp.setEmpSalary(request.getEmpSalary());
            employees.add(emp);
        }

        return employeeRepository.saveAll(employees);
    }

    @Override
    public Page<Employee> getAllEmployee(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);

        if (search == null || search.trim().isEmpty()) {
            return employeeRepository.findAll(pageable);
        }

        return employeeRepository.searchEmployees(search, pageable);
    }

    @Override
    @Transactional
    public int deleteEmployeesInRange(Long startId, Long endId) {
        return employeeRepository.deleteByIdRange(startId, endId);
    }

    @Override
    @CacheEvict(value = "employees", key = "#id")
    public void delete(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }

        employeeRepository.deleteById(id);
    }
}
