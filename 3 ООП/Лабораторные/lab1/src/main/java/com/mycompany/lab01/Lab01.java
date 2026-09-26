/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.lab01;

/**
 *
 * @author Денис
 */
public class Lab01 {

    public static void main(String[] args) {
        Employee employee1 = new Employee();
        employee1.setId(0);
        employee1.setFullName("Ivanov I.I");
        employee1.setPosition("engineer");
        employee1.setDepartment("Development department");
        employee1.setSalary(120000);
        
        System.out.println(employee1.getDescription());
        
        Employee employee2 = new Employee();
        employee2.setId(0);
        employee2.setFullName("Petrov R.I");
        employee2.setPosition("engineer");
        employee2.setDepartment("Development department");
        employee2.setSalary(210000);
        
        System.out.println(employee2.getDescription());
        
        Employee employee3 = new Employee();
        employee3.setId(0);
        employee3.setFullName("Sidorov A.I");
        employee3.setPosition("engineer");
        employee3.setDepartment("Development department");
        employee3.setSalary(1200000);
        
        System.out.println(employee3.getDescription());
        
    }
}
