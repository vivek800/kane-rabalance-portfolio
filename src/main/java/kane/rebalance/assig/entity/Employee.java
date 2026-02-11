package kane.rebalance.assig.entity;

import jakarta.persistence.*;

@Table(name = "Employee")
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name ="name")
    private String empName;

    @Column(name = "email")
    private String empEmail;

    @Column(name = "address")
    private String empAdress;

    @Column(name = "salary")
    private double empSalary;

    
    public Employee() {
    }

    // Proper constructor
    public Employee(String empName, String empEmail, String empAdress, double empSalary) {
        this.empName = empName;
        this.empEmail = empEmail;
        this.empAdress = empAdress;
        this.empSalary = empSalary;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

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

    public double getEmpSalary() {
        return empSalary;
    }

    public void setEmpSalary(double empSalary) {
        this.empSalary = empSalary;
    }
}
