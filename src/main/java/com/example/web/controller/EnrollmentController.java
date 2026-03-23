package com.example.web.controller;

import com.example.web.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class EnrollmentController {

	private final EnrollmentService enrollmentService;

	@GetMapping("/my-enrollments")
	public String myEnrollments(@AuthenticationPrincipal UserDetails user, Model model) {
		model.addAttribute("enrollments", enrollmentService.findByStudentUsername(user.getUsername()));
		return "enrollments/my";
	}

	@PostMapping("/courses/{courseId}/enroll")
	@PreAuthorize("hasRole('STUDENT')")
	public String enroll(
			@PathVariable Long courseId,
			@AuthenticationPrincipal UserDetails user,
			RedirectAttributes redirectAttributes) {
		try {
			enrollmentService.enroll(user.getUsername(), courseId);
			redirectAttributes.addFlashAttribute("successMessage", "You are now enrolled.");
		}
		catch (IllegalStateException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/courses/" + courseId;
	}

	@PostMapping("/courses/{courseId}/unenroll")
	@PreAuthorize("hasRole('STUDENT')")
	public String unenroll(
			@PathVariable Long courseId,
			@AuthenticationPrincipal UserDetails user,
			RedirectAttributes redirectAttributes) {
		try {
			enrollmentService.unenroll(user.getUsername(), courseId);
			redirectAttributes.addFlashAttribute("successMessage", "Unenrolled from course.");
		}
		catch (IllegalStateException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/my-enrollments";
	}
}
