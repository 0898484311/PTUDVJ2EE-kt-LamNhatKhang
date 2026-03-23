package com.example.web.controller.admin;

import com.example.web.entity.Category;
import com.example.web.entity.Course;
import com.example.web.repository.CategoryRepository;
import com.example.web.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CRUD học phần /admin/courses; tên class khác CourseController (public) để không trùng bean `courseController`. */
@Controller
@RequestMapping("/admin/courses")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminCourseController {

	private final CourseRepository courseRepository;
	private final CategoryRepository categoryRepository;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("courses", courseRepository.findAll());
		return "admin/courses/list";
	}

	@GetMapping({ "/new", "/add" })
	public String createForm(Model model) {
		Course course = new Course();
		course.setMaxStudents(20);
		course.setCategory(new Category());
		model.addAttribute("course", course);
		model.addAttribute("categories", categoryRepository.findAll());
		return "admin/courses/form";
	}

	@PostMapping
	@Transactional
	public String create(@ModelAttribute Course course, RedirectAttributes redirectAttributes) {
		if (course.getCategory() == null || course.getCategory().getId() == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn danh mục.");
			return "redirect:/admin/courses/new";
		}
		course.setCategory(categoryRepository.findById(course.getCategory().getId()).orElseThrow());
		course.setId(null);
		courseRepository.save(course);
		redirectAttributes.addFlashAttribute("successMessage", "Đã thêm học phần.");
		return "redirect:/admin/courses";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		Course course = courseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid course id"));
		model.addAttribute("course", course);
		model.addAttribute("categories", categoryRepository.findAll());
		return "admin/courses/form";
	}

	@PostMapping("/{id}")
	@Transactional
	public String update(
			@PathVariable Long id,
			@ModelAttribute Course form,
			RedirectAttributes redirectAttributes) {
		Course existing = courseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid course id"));
		existing.setTitle(form.getTitle());
		existing.setDescription(form.getDescription());
		existing.setMaxStudents(form.getMaxStudents());
		existing.setCredits(form.getCredits());
		existing.setLecturer(form.getLecturer());
		existing.setImage(form.getImage());
		if (form.getCategory() != null && form.getCategory().getId() != null) {
			existing.setCategory(categoryRepository.findById(form.getCategory().getId()).orElseThrow());
		}
		courseRepository.save(existing);
		redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật học phần.");
		return "redirect:/admin/courses";
	}

	@PostMapping("/{id}/delete")
	@Transactional
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		if (!courseRepository.existsById(id)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy học phần.");
			return "redirect:/admin/courses";
		}
		courseRepository.deleteById(id);
		redirectAttributes.addFlashAttribute("successMessage", "Đã xóa học phần.");
		return "redirect:/admin/courses";
	}
}
