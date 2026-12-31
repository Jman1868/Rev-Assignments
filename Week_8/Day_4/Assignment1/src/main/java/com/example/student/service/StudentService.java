package com.example.student.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import com.example.student.exception.DuplicateEmailException;
import com.example.student.exception.InvalidStudentException;
import com.example.student.exception.StudentNotFoundException;
import com.example.student.model.Student;
import com.example.student.repository.StudentRepository;

@Service
public class StudentService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"
    );

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student create(Student student) {
        validate(student);
        if (repository.existsByEmailIgnoreCase(student.getEmail().trim())) {
            throw new DuplicateEmailException("A student with this email already exists");
        }
        student.setName(student.getName().trim());
        student.setEmail(student.getEmail().trim());
        return repository.save(student);
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found"));
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new StudentNotFoundException("Student not found");
        }
    }

    private void validate(Student student) {
        if (student == null) {
            throw new InvalidStudentException("Student is required");
        }

        String name = student.getName();
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStudentException("Name is mandatory");
        }
        int nameLength = name.trim().length();
        if (nameLength < 3 || nameLength > 30) {
            throw new InvalidStudentException("Name must contain 3 to 30 characters");
        }

        Integer age = student.getAge();
        if (age == null || age < 18 || age > 60) {
            throw new InvalidStudentException("Age must be between 18 and 60");
        }

        String email = student.getEmail();
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidStudentException("Email is mandatory");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidStudentException("Email must be valid");
        }
    }
}
