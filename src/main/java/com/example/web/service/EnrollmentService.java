package com.example.web.service;

import com.example.web.entity.Course;
import com.example.web.entity.Enrollment;
import com.example.web.entity.Student;
import com.example.web.repository.CourseRepository;
import com.example.web.repository.EnrollmentRepository;
import com.example.web.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

	private final EnrollmentRepository enrollmentRepository;
	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;

	@Transactional(readOnly = true)
	public List<Enrollment> findByStudentUsername(String username) {
		Student student = studentRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Student not found"));
		return enrollmentRepository.findByStudentIdOrderByEnrolledAtDesc(student.getId());
	}

	@Transactional
	public Enrollment enroll(String studentUsername, Long courseId) {
		Student student = studentRepository.findByUsername(studentUsername)
				.orElseThrow(() -> new IllegalArgumentException("Student not found"));
		Course course = courseRepository.findById(courseId)
				.orElseThrow(() -> new IllegalArgumentException("Course not found"));
		if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId)) {
			throw new IllegalStateException("Already enrolled in this course");
		}
		long enrolled = enrollmentRepository.countByCourseId(courseId);
		if (enrolled >= course.getMaxStudents()) {
			throw new IllegalStateException("Course is full");
		}
		Enrollment enrollment = new Enrollment();
		enrollment.setStudent(student);
		enrollment.setCourse(course);
		enrollment.setEnrolledAt(LocalDateTime.now());
		return enrollmentRepository.save(enrollment);
	}

	@Transactional
	public void unenroll(String studentUsername, Long courseId) {
		Student student = studentRepository.findByUsername(studentUsername)
				.orElseThrow(() -> new IllegalArgumentException("Student not found"));
		Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
				.orElseThrow(() -> new IllegalStateException("Not enrolled in this course"));
		enrollmentRepository.delete(enrollment);
	}

	@Transactional(readOnly = true)
	public boolean isEnrolled(String studentUsername, Long courseId) {
		Student student = studentRepository.findByUsername(studentUsername)
				.orElseThrow(() -> new IllegalArgumentException("Student not found"));
		return enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId);
	}
}
