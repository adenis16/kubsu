/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab01;

/**
 *
 * @author Денис
 */
public class Employee {
    private long id;
    
    private String fullname;
    
    private String position;
    
    private String department;
    
    private double salary;
    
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
    
    public String getDescription() {
        return  fullname + " — " + position + " (" + department + ")" + ", " + salary + " руб.";
    }
    
}
