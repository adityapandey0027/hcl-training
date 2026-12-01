
// Employee Management System
// Use Lambda Expressions, Predicate, Function, Consumer, Supplier and Method References.

// Problem statement: Create an Employee Management System that performs the following operations:
// 1. Store employee records.
// 2. Filter employees whose salary is greater than ₹40,000.
// 3. Convert employee names into uppercase.
// 4. Display employee details.
// 5. Supply a default employee name.
// 6. Display all employee names using Method Reference.


import java.util.*;
import java.util.function.*;

class Employee {
    String name;
    int age;
    double salary;

    Employee(String name, int age, double salary) {
        this.name = name;
        this.age = age;
        this.salary = salary;
    }
}

public class Solution {
    public static void main(String[] args) {

        // 1. Store employee records
        List<Employee> employees = new ArrayList<>();

        employees.add(new Employee("Aditya", 21, 50000));
        employees.add(new Employee("Rahul", 23, 35000));
        employees.add(new Employee("Aman", 22, 60000));
        employees.add(new Employee("Priya", 24, 45000));

        // 2. Predicate: Filter salary > 40000
        Predicate<Double> checkCondition = salary -> salary > 40000;

        System.out.println("Employees with salary > 40000:");

        employees.stream()
                .filter(e -> checkCondition.test(e.salary))
                .forEach(e -> System.out.println(
                    e.name + " | " + e.age + " | " + e.salary
                ));

        // 3. Function: Convert names into uppercase
        Function<String, String> convertToUpperCase =
                name -> name.toUpperCase();

        System.out.println("\nEmployee names in uppercase:");

        employees.stream()
                .map(e -> convertToUpperCase.apply(e.name))
                .forEach(System.out::println);

        // 4. Consumer: Display employee details
        Consumer<Employee> displayEmployee = e ->
                System.out.println(
                    "Name: " + e.name +
                    ", Age: " + e.age +
                    ", Salary: " + e.salary
                );

        System.out.println("\nAll Employee Details:");

        employees.forEach(displayEmployee);



        // 5. Supplier: Supply default employee name
        Supplier<String> defaultName = () -> "Unknown Employee";

        System.out.println("\nDefault Employee Name: "
                + defaultName.get());



        // 6. Method Reference: Display employee names
        System.out.println("\nAll Employee Names:");

        employees.stream()
                .map(e -> e.name)
                .forEach(System.out::println);
    }
}
