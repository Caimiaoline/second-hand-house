package com.grp.sptv.service.Impl;

import com.grp.sptv.mapper.NewsMapper;
import com.grp.sptv.model.News;
import com.grp.sptv.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NewsServiceImpl implements NewsService {
	@Autowired
	private NewsMapper newsMapper;

	@Override
	public News getNewsWithTrends(int id) {
		News news = newsMapper.getNewsWithTrends(id);
		if (news == null) {
			throw new RuntimeException("News not found");
		}
		return news;
	}
	@Override
	public List<News> getAllNewsWithTrends() {
		return newsMapper.getAllNewsWithTrends();
	}
}
