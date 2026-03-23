package com.example.web.config;

import com.example.web.entity.Category;
import com.example.web.entity.Course;
import com.example.web.entity.Role;
import com.example.web.entity.Student;
import com.example.web.repository.CategoryRepository;
import com.example.web.repository.CourseRepository;
import com.example.web.repository.RoleRepository;
import com.example.web.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

	private final RoleRepository roleRepository;
	private final StudentRepository studentRepository;
	private final CategoryRepository categoryRepository;
	private final CourseRepository courseRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(String... args) {
		// Xóa tài khoản admin cũ nếu có
		studentRepository.findByEmail("admin@example.com").ifPresent(studentRepository::delete);
		
		if (roleRepository.count() == 0) {
			Role student = new Role();
			student.setName("ROLE_STUDENT");
			Role admin = new Role();
			admin.setName("ROLE_ADMIN");
			roleRepository.save(student);
			roleRepository.save(admin);
		}
		if (studentRepository.findByEmail("admin@example.com").isEmpty()) {
			Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
			Role studentRole = roleRepository.findByName("ROLE_STUDENT").orElseThrow();
			Student admin = new Student();
			admin.setUsername("admin");
			admin.setEmail("admin@example.com");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setFirstName("Admin");
			admin.setLastName("User");
			admin.getRoles().add(adminRole);
			admin.getRoles().add(studentRole);
			studentRepository.save(admin);
			System.out.println("✅ Tài khoản admin đã tạo: admin / admin123");
		}
		if (categoryRepository.count() == 0) {
			Category programming = new Category();
			programming.setName("Programming");
			programming.setDescription("Software development courses");
			Category data = new Category();
			data.setName("Data Science");
			data.setDescription("Analytics and machine learning");
			categoryRepository.save(programming);
			categoryRepository.save(data);
		}

		categoryRepository.findByName("Programming").ifPresent(programming ->
				categoryRepository.findByName("Data Science").ifPresent(data -> seedDemoCourses(programming, data)));

		studentRepository.findByEmail("admin@example.com").ifPresent(s -> {
			if (s.getUsername() == null || s.getUsername().isBlank()) {
				s.setUsername("admin");
				studentRepository.save(s);
			}
		});
	}

	/**
	 * Thêm đủ học phần mẫu để phân trang 5/trang có ít nhất 2 trang (≥8 học phần). Idempotent theo tên.
	 */
	private void seedDemoCourses(Category programming, Category data) {
		record Seed(String title, String description, int maxStudents, int credits, String lecturer, String imageSeed,
				Category category) {
		}

		Seed[] seeds = {
				new Seed("Spring Boot Fundamentals", "Build REST APIs and web apps with Spring Boot.", 30, 4,
						"TS. Nguyễn Văn A", "spring", programming),
				new Seed("Java SE Deep Dive", "Core Java language and JVM essentials.", 25, 3, "PGS.TS Trần Thị B",
						"java", programming),
				new Seed("Introduction to Machine Learning", "Supervised learning workflows.", 20, 5,
						"TS. Lê Minh C", "ml", data),
				new Seed("Cấu trúc dữ liệu và giải thuật", "Danh sách, cây, đồ thị, độ phức tạp.", 40, 4,
						"ThS. Phạm Quang D", "dsa", programming),
				new Seed("Cơ sở dữ liệu", "Mô hình quan hệ, SQL, chuẩn hóa.", 35, 3, "TS. Hoàng Thị E", "db",
						programming),
				new Seed("Lập trình Web Front-end", "HTML, CSS, JavaScript, responsive.", 30, 3, "ThS. Võ Văn F",
						"fe", programming),
				new Seed("Mạng máy tính", "TCP/IP, routing, ứng dụng mạng.", 28, 3, "TS. Đỗ Thị G", "net",
						programming),
				new Seed("Hệ điều hành", "Tiến trình, bộ nhớ, lập lịch CPU.", 32, 4, "PGS.TS Bùi Văn H", "os",
						programming),
				new Seed("Phân tích và thiết kế hệ thống", "UML, use case, kiến trúc phần mềm.", 25, 3,
						"TS. Dương Thị I", "sys", programming),
				new Seed("Bảo mật thông tin", "Mã hóa, xác thực, OWASP cơ bản.", 22, 3, "ThS. Ngô Văn K", "sec",
						programming),
				new Seed("Khai phá dữ liệu", "Tiền xử lý, phân cụm, luật kết hợp.", 24, 4, "TS. Lý Thị L", "dm", data),
				new Seed("Thống kê ứng dụng", "Xác suất, kiểm định, hồi quy.", 26, 3, "TS. Châu Văn M", "stat", data),
		};

		for (Seed s : seeds) {
			if (courseRepository.existsByTitle(s.title())) {
				continue;
			}
			Course c = new Course();
			c.setTitle(s.title());
			c.setDescription(s.description());
			c.setMaxStudents(s.maxStudents());
			c.setCredits(s.credits());
			c.setLecturer(s.lecturer());
			c.setImage("https://picsum.photos/seed/" + s.imageSeed() + "/480/270");
			c.setCategory(s.category());
			courseRepository.save(c);
		}
	}
}
