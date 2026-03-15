package com.grp.sptv.service;

import com.grp.sptv.model.News;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface NewsService {
	News getNewsWithTrends(int id);
	List<News> getAllNewsWithTrends(); // 新增方法
}
