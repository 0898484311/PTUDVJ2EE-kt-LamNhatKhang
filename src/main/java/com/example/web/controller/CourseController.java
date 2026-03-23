package com.example.web.controller;

import com.example.web.entity.Course;
import com.example.web.repository.CategoryRepository;
import com.example.web.repository.CourseRepository;
import com.example.web.repository.EnrollmentRepository;
import com.example.web.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseController {

	private final CourseRepository courseRepository;
	private final CategoryRepository categoryRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final EnrollmentService enrollmentService;

	@GetMapping
	public String listCourses(Model model) {
		var courses = courseRepository.findAll();
		var enrolledCounts = new java.util.HashMap<Long, Long>();
		courses.forEach(c -> enrolledCounts.put(c.getId(), enrollmentRepository.countByCourseId(c.getId())));
		model.addAttribute("courses", courses);
		model.addAttribute("enrolledCounts", enrolledCounts);
		model.addAttribute("categories", categoryRepository.findAll());
		return "courses/list";
	}

	@GetMapping("/{id}")
	public String courseDetail(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails user) {
		return courseRepository.findById(id)
				.map(course -> {
					model.addAttribute("course", course);
					model.addAttribute("enrolledCount", enrollmentRepository.countByCourseId(id));
					if (user != null) {
						model.addAttribute("isEnrolled", enrollmentService.isEnrolled(user.getUsername(), id));
					}
					return "courses/detail";
				})
				.orElse("redirect:/courses");
	}
}
