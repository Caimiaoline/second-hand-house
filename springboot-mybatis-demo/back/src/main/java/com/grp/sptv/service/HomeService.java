package com.grp.sptv.service;

import com.grp.sptv.mapper.HomeMapper;
import com.grp.sptv.model.home.House;
import com.grp.sptv.model.home.SearchParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomeService  {
    @Autowired
    private HomeMapper homeMapper;

    public List<String> getProvince(){
        return  homeMapper.getProvince();
    }

    public List<String> getDistrict(String province){
        return homeMapper.getDistrict(province);
    }

    public List<String> getPosition() {
        return homeMapper.getPosition();
    }

    public List<String> getHux() {
        return homeMapper.getHux();
    }

    public List<String> getFitment() {
        return homeMapper.getFitment();
    }

    public List<String> getType1() {
        return homeMapper.getType1();
    }

    public List<String> getYear() {
        return homeMapper.getYear();
    }

    public List<House> searchProjects(SearchParams searchParams) {

        return homeMapper.search(searchParams);
    }
}
