package com.example.web.controller;

import com.example.web.entity.Course;
import com.example.web.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

	/** Đề bài: mỗi trang đúng 5 học phần (luôn cố định, kể cả khi URL có tham số size khác). */
	public static final int HOME_PAGE_SIZE = 5;

	private final CourseRepository courseRepository;

	/**
	 * Trang Home: danh sách học phần có phân trang (5 học phần / trang).
	 */
	@GetMapping({ "/", "/home" })
	public String home(
			@PageableDefault(size = HOME_PAGE_SIZE, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
			Model model) {
		Pageable fixedSize = PageRequest.of(
				pageable.getPageNumber(),
				HOME_PAGE_SIZE,
				pageable.getSort().isSorted() ? pageable.getSort() : Sort.by(Sort.Direction.ASC, "id"));
		Page<Course> coursePage = courseRepository.findAll(fixedSize);
		model.addAttribute("coursePage", coursePage);
		model.addAttribute("homePageSize", HOME_PAGE_SIZE);
		return "home";
	}
}
