package com.grp.sptv.service;

import com.grp.sptv.model.Houses;

import java.util.List;

public interface HouseService {
    List<Houses> getAllHouses();
    List<Houses> getHousesByPdid(Integer pdid);
}
