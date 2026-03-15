package com.grp.sptv.service.Impl;

import com.grp.sptv.mapper.HouseMapper;
import com.grp.sptv.model.Houses;
import com.grp.sptv.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HouseServiceImpl implements HouseService {
    @Autowired
    private HouseMapper houseMapper;

    @Override
    public List<Houses> getAllHouses() {
        return houseMapper.getAllHouses();
    }
    @Override
    public List<Houses> getHousesByPdid(Integer pdid) {
        return houseMapper.getHousesByPdid(pdid);
    }
}
