/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab4;
import java.util.Objects;
/**
 *
 * @author Денис
 */
public class Student {
    private int id;
    private String fullName;
    private String groupNumber;
    private int age;
    private double averageGrade;
    
    public Student(int id, String fullName, String groupNumber, int age, double averageGrade) 
    {
        this.id = id;
        this.fullName = fullName;
        this.groupNumber = groupNumber;
        this.age = age;
        this.averageGrade = averageGrade;
    }
    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getGroupNumber() { return groupNumber; }
    public int getAge() { return age; }
    public double getAverageGrade() { return averageGrade; }
    
    @Override
    public String toString() {
        return fullName + " Group: " + groupNumber + " Age: " + age + " Average grade: " + averageGrade;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return id == student.id &&
               age == student.age &&
               Double.compare(student.averageGrade, averageGrade) == 0 &&
               Objects.equals(fullName, student.fullName) &&
               Objects.equals(groupNumber, student.groupNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, fullName, groupNumber, age, averageGrade);
    }
    
    }

