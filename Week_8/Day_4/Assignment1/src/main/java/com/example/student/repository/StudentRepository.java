package com.example.student.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;
import com.example.student.model.Student;

@Repository
public class StudentRepository {
    private final List<Student> students = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public synchronized Student save(Student student) {
        if (student.getId() == null) {
            student.setId(nextId.getAndIncrement());
            students.add(student);
            return student;
        }

        int index = findIndexById(student.getId());
        if (index >= 0) {
            students.set(index, student);
        }
        return student;
    }

    public synchronized List<Student> findAll() {
        return new ArrayList<>(students);
    }

    public synchronized Optional<Student> findById(Long id) {
        return students.stream()
                .filter(student -> student.getId().equals(id))
                .findFirst();
    }

    public synchronized boolean existsByEmailIgnoreCase(String email) {
        return students.stream()
                .anyMatch(student -> student.getEmail().equalsIgnoreCase(email));
    }

    public synchronized boolean deleteById(Long id) {
        int index = findIndexById(id);
        if (index < 0) {
            return false;
        }
        students.remove(index);
        return true;
    }

    public synchronized void deleteAll() {
        students.clear();
        nextId.set(1);
    }

    private int findIndexById(Long id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
