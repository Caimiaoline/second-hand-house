package com.grp.sptv.controller;

import com.grp.sptv.model.News;
import com.grp.sptv.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/news")
public class NewsController {
	@Autowired
	private NewsService newsService;

	@GetMapping("/{id}")
	public ResponseEntity<News> getNewsWithTrends(@PathVariable int id) {
		News news = newsService.getNewsWithTrends(id);
		return ResponseEntity.ok(news);
	}

	@GetMapping("/all")
	public ResponseEntity<List<News>> getAllNewsWithTrends() {
		List<News> newsList = newsService.getAllNewsWithTrends();
		return ResponseEntity.ok(newsList);
	}
}
