package com.grp.sptv.mapper;

import com.grp.sptv.model.Houses;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HouseMapper {
    // 使用注解的方式查询所有房产信息
    @Select("SELECT * FROM house")
    List<Houses> getAllHouses();
    @Select("SELECT * FROM house WHERE PDID = #{pdid}")
    List<Houses> getHousesByPdid(Integer pdid);
}
