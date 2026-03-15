package com.grp.sptv.mapper;

import com.grp.sptv.model.home.House;
import com.grp.sptv.model.home.SearchParams;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HomeMapper {

    List<String> getProvince();
    List<String> getDistrict(@Param("province")String province);
    List<String> getPosition();
    List<String> getHux();
    List<String> getFitment();
    List<String> getType1();
    List<String> getYear();
    List<House> search(@Param("searchParams")SearchParams searchParams);
}
