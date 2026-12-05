package com.example.practice8.service;

import com.example.practice8.entity.Student;
import com.example.practice8.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student not found"
                        ));
    }

    public Student create(Student student) {
        student.setId(null);
        return repository.save(student);
    }

    public void delete(Long id) {
        Student student = getById(id);
        repository.delete(student);
    }
}