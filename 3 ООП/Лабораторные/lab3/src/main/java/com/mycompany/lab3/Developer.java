/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab3;

/**
 *
 * @author s0205516
 */
public class Developer extends Employee {
    String programmingLanguage;
    
    double techBonus;
    
    public Developer(String fullname, String position, String department, double salary, String programmingLanguage, double techbonus) {
        super(fullname, position, department, salary);
        this.programmingLanguage = programmingLanguage;
        this.techBonus = techBonus;
    }
    @Override
    public double calculateBonus() {
        return salary * 0.1;
    }
    @Override
    public String toString() {
        return fullname + " — " + position + " (" + department + ")";
    }
}
