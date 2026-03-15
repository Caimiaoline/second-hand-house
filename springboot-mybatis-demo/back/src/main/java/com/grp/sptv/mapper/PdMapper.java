package com.grp.sptv.mapper;

import com.grp.sptv.model.Pd;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PdMapper {
    @Select("SELECT pdid, province, district FROM pd")
    List<Pd> getAllPdOptions();
    @Select("SELECT pdid FROM pd WHERE district = #{districtName}")
    Integer getPdidByDistrict(String districtName);
}
