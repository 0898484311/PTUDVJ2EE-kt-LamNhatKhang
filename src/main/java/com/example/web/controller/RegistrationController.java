package com.example.web.controller;

import com.example.web.dto.StudentRegistrationDto;
import com.example.web.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

	private final StudentService studentService;

	@GetMapping("/register")
	public String showRegistrationForm(Model model) {
		model.addAttribute("student", new StudentRegistrationDto());
		return "register";
	}

	@PostMapping("/register")
	public String register(
			@Valid @ModelAttribute("student") StudentRegistrationDto dto,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return "register";
		}
		try {
			studentService.register(dto);
			redirectAttributes.addFlashAttribute("successMessage", "Đăng ký thành công. Vui lòng đăng nhập.");
			return "redirect:/login";
		}
		catch (IllegalArgumentException ex) {
			String msg = ex.getMessage();
			if (msg != null && msg.toLowerCase().contains("username")) {
				bindingResult.rejectValue("username", "username.duplicate", msg);
			}
			else {
				bindingResult.rejectValue("email", "email.duplicate", msg);
			}
			return "register";
		}
	}
}
