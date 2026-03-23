package com.example.web.repository;

import com.example.web.entity.Enrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

	@EntityGraph(attributePaths = { "course", "course.category" })
	List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(Long studentId);

	boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

	Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

	long countByCourseId(Long courseId);
}
