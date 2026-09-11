package com.yoshikawa.watchchecker.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.yoshikawa.watchchecker.domain.Watch;
import com.yoshikawa.watchchecker.mapper.WatchMapper;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class WatchController {
	private final WatchMapper mapper;


	@GetMapping("/watches")
	public String list(String modelName, Model model) {
		List<Watch> watches;

		if (modelName == null || modelName.isBlank()) {
			watches = mapper.selectAll();
		} else {
			watches = mapper.searchByModelName(modelName);
		}
		model.addAttribute("watches", watches);
		model.addAttribute("today", LocalDate.now());
		return "watches/list";
	}

//	@GetMapping("/watches/add")
//	public String add() {
//		return "watches/add";
//	}
	
	@GetMapping("/watches/add")
	public String add(Model model) {
		model.addAttribute("watch", new Watch());
		return "watches/add";
	}

	@PostMapping("/watches/add")
	public String add(@Valid Watch watch,BindingResult result) {
		
//		System.out.println("watch = " + watch);
//		System.out.println("Errors = " + result);
		
		if(result.hasErrors()){
			return "watches/add";
		}
		mapper.insert(watch);
		return "redirect:/watches";
	}

	@GetMapping("/watches/detail")
	public String detail(Integer id, Model model) {
		Watch watch = mapper.selectById(id);
		model.addAttribute("watch", watch);
		return "watches/detail";
	}

	@GetMapping("/watches/edit")
	public String edit(Integer id, Model model) {
		Watch watch = mapper.selectById(id);
		model.addAttribute("watch", watch);
		return "watches/edit";
	}

	@PostMapping("/watches/edit")
	public String update(Watch watch) {
		mapper.update(watch);
		return "redirect:/watches";
	}

	@PostMapping("/watches/delete")
	public String delete(Integer id) {
		mapper.deleteById(id);
		return "redirect:/watches";
	}

	@PostMapping("/watches/use")
	public String use(Integer id) {
		mapper.updateLastUsedAt(id);
		return "redirect:/watches";
	}
	
	//		@GetMapping("/watches")
	//		public String list(Model model) {
	//				List<Watch> watches = mapper.selectAll();
	//				model.addAttribute("watches",watches);
	//				return "watches/list";
	//		}

}
