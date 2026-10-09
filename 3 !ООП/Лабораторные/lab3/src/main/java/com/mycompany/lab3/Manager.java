/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab3;

/**
 *
 * @author s0205516
 */
public class Manager extends Employee{
    
    private int subordinatesCount;
    
    public Manager(String fullname, String position, String department, double salary, int subordinatesCount ) {
        super(fullname, position, department, salary);
        this.subordinatesCount = subordinatesCount;
    }
    
    @Override
    public double calculateBonus() {
        return salary * 0.15;
    }
    
    public int generateReport() {
        return subordinatesCount;
    }
    @Override
    public String toString() {
        return fullname + " — " + position + " (" + department + ")";
    }
    
}
