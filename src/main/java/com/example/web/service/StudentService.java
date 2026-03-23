package com.example.web.service;

import com.example.web.dto.StudentRegistrationDto;
import com.example.web.entity.Role;
import com.example.web.entity.Student;
import com.example.web.repository.RoleRepository;
import com.example.web.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {

	private final StudentRepository studentRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public Student register(StudentRegistrationDto dto) {
		String username = dto.getUsername().trim();
		String email = dto.getEmail().trim().toLowerCase();
		if (studentRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username is already taken");
		}
		if (studentRepository.existsByEmail(email)) {
			throw new IllegalArgumentException("Email is already registered");
		}
		Role studentRole = roleRepository.findByName("ROLE_STUDENT")
				.orElseThrow(() -> new IllegalStateException("ROLE_STUDENT is not configured"));
		Student student = new Student();
		student.setUsername(username);
		student.setEmail(email);
		student.setPassword(passwordEncoder.encode(dto.getPassword()));
		student.setFirstName(username);
		student.setLastName("");
		student.getRoles().add(studentRole);
		return studentRepository.save(student);
	}
}
