package com.example.web.repository;

import com.example.web.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

	@EntityGraph(attributePaths = "category")
	@Override
	List<Course> findAll();

	@EntityGraph(attributePaths = "category")
	@Override
	Optional<Course> findById(Long id);

	@EntityGraph(attributePaths = "category")
	@Override
	Page<Course> findAll(Pageable pageable);

	List<Course> findAllByCategoryId(Long categoryId);

	boolean existsByTitle(String title);
}
