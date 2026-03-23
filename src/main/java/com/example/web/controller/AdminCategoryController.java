package com.example.web.controller;

import com.example.web.entity.Category;
import com.example.web.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

	private final CategoryRepository categoryRepository;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("categories", categoryRepository.findAll());
		return "admin/categories/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("category", new Category());
		return "admin/categories/form";
	}

	@PostMapping
	public String create(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
		categoryRepository.save(category);
		redirectAttributes.addFlashAttribute("successMessage", "Category saved.");
		return "redirect:/admin/categories";
	}

	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Category category = categoryRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid category"));
		model.addAttribute("category", category);
		return "admin/categories/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @ModelAttribute Category form, RedirectAttributes redirectAttributes) {
		Category existing = categoryRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid category"));
		existing.setName(form.getName());
		existing.setDescription(form.getDescription());
		categoryRepository.save(existing);
		redirectAttributes.addFlashAttribute("successMessage", "Category updated.");
		return "redirect:/admin/categories";
	}
}
