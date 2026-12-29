package com.cts;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.cts.beans.Department;

public class Main {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            Department department = context.getBean("dpt1", Department.class);
            department.display();
        }
    }
}
