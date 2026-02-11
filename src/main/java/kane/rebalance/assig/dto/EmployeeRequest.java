package kane.rebalance.assig.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Positive;

public class EmployeeRequest {

    @NotBlank(message = "Employee name is mandatory")
    @Size(min = 3, max = 50, message = "Employee name must be between 3 and 50 characters")
    private String empName;

    @NotBlank(message = "Employee email is mandatory")
    @Email(message = "Invalid email format")
    private String empEmail;

    @NotBlank(message = "Employee address is mandatory")
    private String empAdress;

    @NotNull(message = "Salary is mandatory")
    @Positive(message = "Salary must be greater than 0")
    private Double empSalary;

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public String getEmpEmail() {
        return empEmail;
    }

    public void setEmpEmail(String empEmail) {
        this.empEmail = empEmail;
    }

    public String getEmpAdress() {
        return empAdress;
    }

    public void setEmpAdress(String empAdress) {
        this.empAdress = empAdress;
    }

    public Double getEmpSalary() {
        return empSalary;
    }

    public void setEmpSalary(Double empSalary) {
        this.empSalary = empSalary;
    }
}
