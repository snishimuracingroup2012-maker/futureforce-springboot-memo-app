package com.lesson.memo.controller;

import java.time.LocalDateTime;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.lesson.memo.model.Admin;
import com.lesson.memo.repository.AdminRepository;



@Controller
@RequestMapping("/admin")
public class AdminController {
	
	@Autowired
	private AdminRepository adminRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@GetMapping("/signup")
	public String showSignupForm(Model model) {
		model.addAttribute("admin", new Admin());
		return "admin-signup";//登録画面の表示
	}
	
	@GetMapping("/signin")
	public String showSigninForm() {
		return "admin-signin";//ログイン画面の表示
	}
	
	@PostMapping("/create")
	public String create(@ModelAttribute @Valid Admin admin,
		BindingResult result) {
		if (result.hasErrors()) {
			return "admin-signup";
		}
		if(adminRepository.findByEmail(admin.getEmail()).isPresent()) {
			result.rejectValue("email","duplicate","このメールアドレスは既に登録されています");
			return "admin-signup";
		}
		admin.setCreatedAt(LocalDateTime.now());
		admin.setUpdatedAt(LocalDateTime.now());
		//パスワードのハッシュ化
		String password = admin.getPassword();
		String encodedPassword = passwordEncoder.encode(password);
		admin.setPassword(encodedPassword);
		
		adminRepository.save(admin);
		return "redirect:/admin/signin";
	}
		
}
