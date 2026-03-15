package com.grp.sptv.service;

import com.grp.sptv.repository.RegionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RegionService {

    @Autowired
    private RegionRepository regionRepository;

    // 从数据库获取所有省份和地区
    public List<Map<String, String>> getAllRegions() {
        List<Object[]> regions = regionRepository.findAllRegions(); // 查询数据库
        List<Map<String, String>> regionList = new ArrayList<>();

        // 遍历查询结果，封装为 List<Map> 返回
        for (Object[] region : regions) {
            if (region.length >= 2) { // 确保数据是有效的
                Map<String, String> regionMap = new HashMap<>();
                regionMap.put("province", (String) region[0]);  // 获取省份
                regionMap.put("district", (String) region[1]);  // 获取地区 (district)
                regionList.add(regionMap);
            }
        }

        return regionList;  // 返回查询到的省份和地区列表
    }

    // 根据省份获取该省份下的所有地区
    public List<String> getCitiesByProvince(String province) {
        List<Map<String, String>> allRegions = getAllRegions();  // 获取所有省份和地区
        List<String> cities = new ArrayList<>();

        // 遍历所有的省份地区数据，筛选出属于指定省份的城市
        for (Map<String, String> region : allRegions) {
            if (region.get("province").equals(province)) {
                cities.add(region.get("district"));
            }
        }

        return cities;  // 返回指定省份的所有城市
    }
}
