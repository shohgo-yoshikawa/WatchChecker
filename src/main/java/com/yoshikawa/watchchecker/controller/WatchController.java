package com.yoshikawa.watchchecker.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.yoshikawa.watchchecker.domain.Admin;
import com.yoshikawa.watchchecker.domain.Watch;
import com.yoshikawa.watchchecker.mapper.AdminMapper;
import com.yoshikawa.watchchecker.mapper.WatchMapper;

import lombok.RequiredArgsConstructor;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncorder;

@Controller
@RequiredArgsConstructor
public class WatchController {
	private final WatchMapper mapper;
	private final AdminMapper adminMapper;
	private final BCryptPasswordEncoder passwordEncoder;
	private final HttpSession session;
	

	//時計一覧	
	@GetMapping("/watches")
	public String list(String modelName, Model model) {
		
		if(session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		List<Watch> watches;

		if (modelName == null || modelName.isBlank()) {
			watches = mapper.selectAll();
		} else {
			watches = mapper.searchByModelName(modelName);
		}
		model.addAttribute("watches", watches);

		//今日の日付を画面に渡す
		model.addAttribute("today", LocalDate.now());
		return "watches/list";
	}

	//	@GetMapping("/watches/add")
	//	public String add() {
	//		return "watches/add";
	//	}

	//	@GetMapping("/watches/add")
	//	public String add(Model model) {
	//		model.addAttribute("watch", new Watch());
	//		return "watches/add";
	//	}
	
	//時計登録画面
	@GetMapping("/watches/add")
	public String add(Model model) {
		
		if(session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		Watch watch = new Watch();
		watch.setDriveType("自動巻き");
		model.addAttribute("watch", watch);
		return "watches/add";
	}
	
	//ログイン画面
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
//	@PostMapping("/login")
//	public String login(String loginId,String loginPass) {
//		Admin admin = adminMapper.findByLoginId(loginId);
//		System.out.println("admin = " + admin);
//		return "login";
//	}
	
	@PostMapping("/login")
	public String login(String loginId,String loginPass, Model model) {
		Admin admin = adminMapper.findByLoginId(loginId);
		
//		System.out.println("loginId = " + loginId);
//	    System.out.println("admin = " + admin);
		
//		if(admin == null || !passwordEncoder.matches(loginId,admin.getLoginPass())) {
		if(admin == null || !passwordEncoder.matches(loginPass,admin.getLoginPass())) {
		model.addAttribute("error","ログインIDまたはパスワードが正しくありません");
		return "login";
	}
		session.setAttribute("loginAdmin", admin);
		
		return "redirect:/watches";
	}	
	
	@GetMapping("/logout")
	public String logout() {
		session.invalidate();
		return "redirect:/login?logout";
	}

	@PostMapping("/watches/add")
	public String add(@Valid Watch watch, BindingResult result) {

		//		System.out.println("watch = " + watch);
		//		System.out.println("Errors = " + result);

		if (result.hasErrors()) {
			return "watches/add";
		}
		mapper.insert(watch);
		return "redirect:/watches";
	}

	@GetMapping("/watches/detail")
	public String detail(Integer id, Model model) {
		
		if(session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		Watch watch = mapper.selectById(id);
		model.addAttribute("watch", watch);
		return "watches/detail";
	}

	@GetMapping("/watches/edit")
	public String edit(Integer id, Model model) {
		
		if(session.getAttribute("loginAdmin") == null ) {
			return "redirect:/login";
		}
		
		Watch watch = mapper.selectById(id);
		model.addAttribute("watch", watch);
		return "watches/edit";
	}

	@PostMapping("/watches/edit")
	public String update(@Valid Watch watch, BindingResult result) {
		
		if(session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		if(result.hasErrors()) {
			return "watches/edit";
		}
		
		mapper.update(watch);
//		return "redirect:/watches";
		return "redirect:/watches/detail?id=" + watch.getId();
	}

	@PostMapping("/watches/delete")
	public String delete(Integer id) {
		
		if(session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		mapper.deleteById(id);
		return "redirect:/watches";
	}

	@PostMapping("/watches/use")
	public String use(Integer id) {
		if (session.getAttribute("loginAdmin") == null) {
			return "redirect:/login";
		}
		
		mapper.updateLastUsedAt(id);
//				return "redirect:/watches";
//		return "redirect:/watches/detail?id=" + id;
//		return "redirect:/watches?usedId=" + id;
		return "redirect:/watches/detail?id=" + id;
	}

	//		@GetMapping("/watches")
	//		public String list(Model model) {
	//				List<Watch> watches = mapper.selectAll();
	//				model.addAttribute("watches",watches);
	//				return "watches/list";
	//		}
	//	public long getDaysSinceLastUsed(LocalDate lastUsedAt) {
	//		if (lastUsedAt == null) {
	//			retuqwn -1; // 未使用の場合は-1を返す
	//		}
	//		LocalDate today = LocalDate.now();
	//		return java.time.temporal.ChronoUnit.DAYS.between(lastUsedAt, today);
	//	}

}