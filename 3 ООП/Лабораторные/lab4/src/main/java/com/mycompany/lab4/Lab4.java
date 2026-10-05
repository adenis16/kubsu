/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.lab4;
import java.util.*;
import java.util.stream.Collectors;
/**
 *
 * @author Денис
 */
public class Lab4 {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1,  "John Smith",         "G1", 19, 4.7));
        students.add(new Student(2,  "Peter Johnson",      "G1", 20, 4.2));
        students.add(new Student(3,  "Sergey Taylor",      "G1", 18, 4.3));
        students.add(new Student(4,  "Anna Williams",      "G2", 18, 4.6));
        students.add(new Student(5,  "Alex Davis",         "G1", 22, 3.8));
        students.add(new Student(6,  "Mary Miller",        "G3", 19, 5.0));
        students.add(new Student(7,  "Dmitry Wilson",      "G3", 20, 4.5));
        students.add(new Student(8,  "Olga Moore",         "G2", 21, 4.8));
        students.add(new Student(3,  "Sergey Taylor",      "G1", 18, 4.3));
        students.add(new Student(10, "Kate Anderson",      "G3", 22, 4.1));
        
        System.out.println("Sorted by name");
        
        List<Student> sortedByName = students.stream().sorted(Comparator.comparing(Student::getFullName)).collect(Collectors.toList());
        for (Student student : sortedByName) 
            System.out.println(student.toString());
        
        System.out.println("Sorted by age");
        
        List<Student> sortedByAge = students.stream().sorted(Comparator.comparing(Student::getAge)).collect(Collectors.toList());
        for (Student student : sortedByAge) 
            System.out.println(student.toString());
        
        System.out.println("Sorted by average grade");
        List<Student> sortedByAverageGrade = students.stream().sorted(Comparator.comparing(Student::getAverageGrade)).collect(Collectors.toList());
        for (Student student : sortedByAverageGrade) 
            System.out.println(student.toString());
        
        System.out.println("Unique students: ");
        Set<Student> uniqueStudents = new HashSet();
        for (Student student : students) {
            uniqueStudents.add(student);
        }
        for (Student student : uniqueStudents) {
            System.out.println(student);
        }
        
        Map<String, List<Student>> studentsByGroups = students.stream().collect(Collectors.groupingBy(Student::getGroupNumber));
        
        System.out.println("Filtered by AverageGrade > 4.5");
        List<Student> filteredStudents = students.stream().filter(s -> s.getAverageGrade() > 4.5).collect(Collectors.toList());
        for (Student student : filteredStudents) {
            System.out.println(student.toString());
        }
        
        System.out.println("Average age by groups");

        Map<String, Double> averageAgeByGroups = students.stream().collect(Collectors.groupingBy(Student::getGroupNumber, Collectors.averagingInt(Student::getAge)));

        for (Map.Entry<String, Double> entry : averageAgeByGroups.entrySet()) {
            System.out.printf("Group: %s, average age = %.2f%n", entry.getKey(), entry.getValue());
        }
    }
}