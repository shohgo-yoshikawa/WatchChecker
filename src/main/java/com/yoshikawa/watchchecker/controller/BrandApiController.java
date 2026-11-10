package com.yoshikawa.watchchecker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yoshikawa.watchchecker.domain.Brand;
import com.yoshikawa.watchchecker.mapper.BrandMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandApiController {
	private final BrandMapper mapper;
	
	@GetMapping
	public List<Brand> getBrands(){
		return mapper.selectAll()
;	}

}
