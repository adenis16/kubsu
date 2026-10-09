/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab3;

/**
 *
 * @author s0205516
 */
public class Employee {
    protected static int counter = 0;
    
    protected long id;
    
    protected String fullname;
    
    protected String position;
    
    protected String department;
    
    protected double salary;
    
    public static int getCounter() { return counter; }
    
    public long getId() { return id; }
    
    public String getFullName() { return fullname; }
    
    public String getPosition() { return position; }
    
    public String getDepartment() { return department; }
    
    public double getSalary() { return salary; }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public void setFullName(String fullname) {
        if (fullname.isBlank()) 
            throw new IllegalArgumentException("Имя не может быть пустым");
        this.fullname = fullname;
    }
    
    public void setPosition(String position) {
        if (position.isBlank()) 
            throw new IllegalArgumentException("Должность не может быть пустым");
        this.position = position;
    }
    
    public void setDepartment(String department) {
        if (department.isBlank()) 
            throw new IllegalArgumentException("Отдел не может быть пустым");
        this.department = department;
    }
    
    public void setSalary(double salary) {
        if (salary < 0) 
            throw new IllegalArgumentException("Зарплата не может быть меньше нуля");
        this.salary = salary;
    }
    // Метод с перегрузкой
    public String getDescription() {
        return  fullname + " — " + position + " (" + department + ")" + ", " + salary + " руб.";
    }
    public String getDescription(boolean withSalary) { 
        return fullname + " — " + position + " (" + department + ")";
    }
    // Конструктор со всеми параметрами
    public Employee(String fullname, String position, String department, double salary) {
        this.id = counter++; 
        
        setFullName(fullname);
        
        setPosition(position);
        
        setDepartment(department);
        
        setSalary(salary);
    }
    // Конструктор без параметров
    public Employee() {
        this("Unknown", "Unknown", "Unknown", 0);
    }
    // Конструктор только fullname, position, department
    public Employee(String fullname, String position, String department) {
        setFullName(fullname);
        setPosition(position);
        setDepartment(department);
    }
    // Фабричный метод
    public static Employee createEmployee(String fullname, String position, String department, double salary) {
        return new Employee(fullname, position, department, salary);
    }
    
    public double calculateBonus() {
        return salary * 0.05;
    }
    
    @Override
    public String toString() {
        return fullname + " — " + position + " (" + department + ")";
    }
    
    
}
