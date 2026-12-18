package com.naveen.model;

public class Employee {
    private Integer id;
    private String name;
    private String email;
    private String department;
    private Double salary;


    public Employee(Integer id, String name,String email, String department, double salary) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.salary = salary;
        this.department = department;

    }

    public Employee() {
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }
    public void setEmail(String email){this.email = email;}

    public String getDepartment() {
        return department;
    }

    public Double getSalary() {
        return salary;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() { return email;}


    @Override
    public String toString() {
        return "Employee{" + "id=" + id + ",name=" + name + ",department=" + department + ",salary=" + salary + "}";
    }
}

