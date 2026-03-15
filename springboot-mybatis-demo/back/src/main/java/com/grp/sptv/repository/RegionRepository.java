package com.grp.sptv.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.grp.sptv.Entity.Region; // 引入实体类

import java.util.List;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {

    // 查询所有省份和地区
    @Query("SELECT r.province, r.district FROM Region r")
    List<Object[]> findAllRegions();

    // 根据省份查询所有地区
    @Query("SELECT r.district FROM Region r WHERE r.province = :province")
    List<String> findCitiesByProvince(String province);
}
