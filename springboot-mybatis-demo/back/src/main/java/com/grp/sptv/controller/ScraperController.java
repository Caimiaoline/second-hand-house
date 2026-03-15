package com.grp.sptv.controller;
import com.grp.sptv.service.ScraperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/scraper")
public class ScraperController {

	@Autowired
	private ScraperService scraperService;
}
