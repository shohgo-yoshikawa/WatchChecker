package com.yoshikawa.watchchecker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yoshikawa.watchchecker.domain.Watch;
import com.yoshikawa.watchchecker.mapper.WatchMapper;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/watches")
@RequiredArgsConstructor

public class WatchApiController {
		private final WatchMapper mapper;
		
		@GetMapping
		public List<Watch> getWatches(){
			return mapper.selectAll();
		}
		
		@GetMapping("/{id}")
		public Watch getWatch(@PathVariable Integer id) {
			return mapper.selectById(id);
		}
		
		@PostMapping
		public Watch addWatch(@RequestBody Watch watch) {
			mapper.insert(watch);
			return watch;
		}
		
		
		
}
