package com.grp.sptv.service;

import com.grp.sptv.mapper.PdMapper;
import com.grp.sptv.model.Pd;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PdService {
    @Autowired
    private PdMapper pdMapper;

    public List<Pd> getAllPdOptions() {
        return pdMapper.getAllPdOptions();
        // 获取所有区域选项
    }
    public Integer getPdidByDistrict(String districtName) {
        return pdMapper.getPdidByDistrict(districtName);
    }
}
