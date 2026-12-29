package com.cts;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cts.beans.Department;
import com.cts.beans.Employee;

@Configuration
public class AppConfig {

    @Bean
    public Employee emp1() {
        return new Employee(10, "Coffee Creamer", 9999999);
    }

    @Bean
    public Employee emp2() {
        return new Employee(11, "Orange Juice", 9999999);
    }

    @Bean
    public Employee emp3() {
        return new Employee(12, "Irish Cream", 9999999);
    }

    @Bean
    public Department dpt1() {
        Department department = new Department();
        department.setId(233);
        department.setName("Transportation");
        department.setEmployees(List.of(emp1(), emp2(), emp3()));
        return department;
    }
}
