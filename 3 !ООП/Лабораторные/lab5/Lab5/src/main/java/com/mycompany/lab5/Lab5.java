/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.lab5;

/**
 *
 * @author Денис
 */
public class Lab5 {

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(6);
        stack.push(79);
        stack.push(475);
        
        System.out.println("Last element " + stack.peek());
        System.out.println("Size " + stack.size());
        
        stack.pop();
        stack.pop();
        
        System.out.println("Size " + stack.size());
        
        stack.pop();
        stack.pop();
        
        System.out.println("isEmpty - " + stack.isEmpty());
        
    }
}
