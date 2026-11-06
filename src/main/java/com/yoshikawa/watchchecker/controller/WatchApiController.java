package com.yoshikawa.watchchecker.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
//		public Watch getWatch(@PathVariable Integer id) {
		public ResponseEntity<Watch> getWatch(@PathVariable Integer id) {
		
			Watch watch = mapper.selectById(id);
//			return mapper.selectById(id);
			
			if(watch == null) {
				return ResponseEntity.notFound().build();
			}
			
			return ResponseEntity.ok(watch);
		}
		
		@PostMapping
		public Watch addWatch(@RequestBody Watch watch) {
			mapper.insert(watch);
			return watch;
		}
		
//		20261104更新
		@PutMapping("/{id}")
//		public Watch updateWatch(
		public ResponseEntity<Watch> updateWatch(
				@PathVariable Integer id,
				@RequestBody Watch watch) {
			
			watch.setId(id);
//			mapper.update(watch);
			int result = mapper.update(watch);
			
			if(result == 0) {
				return ResponseEntity.notFound().build();
			}
			
			return ResponseEntity.ok(watch);
			
//			return watch;
		}
		
		@DeleteMapping("/{id}")
//		public int deleteWatch(@PathVariable Integer id) {
		public ResponseEntity<Void> deleteWatch(@PathVariable Integer id) {
			int result = mapper.deleteById(id);
			if(result==0) {
				return ResponseEntity.notFound().build();
			}
//			return mapper.deleteById(id);
			return ResponseEntity.noContent().build();
		}
		
		//稼働記録
		@PostMapping("/{id}/use")
		public ResponseEntity<Void> recordUsage(@PathVariable Integer id){
			int result = mapper.updateLastUsedAt(id);
			if(result == 0) {
				return ResponseEntity.notFound().build();
			}
			return ResponseEntity.noContent().build();
		}
		
		
		
		
}
