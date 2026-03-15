package com.grp.sptv.mapper;

import com.grp.sptv.model.News;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NewsMapper {
	News getNewsWithTrends(int id);
	List<News> getAllNewsWithTrends(); // 新增方法
}
