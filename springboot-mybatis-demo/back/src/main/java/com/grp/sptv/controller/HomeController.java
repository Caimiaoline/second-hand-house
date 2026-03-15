package com.grp.sptv.controller;

import com.grp.sptv.model.home.House;
import com.grp.sptv.model.home.SearchParams;
import com.grp.sptv.service.HomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home")
public class HomeController {
    @Autowired
    private HomeService homeService;

    @PostMapping("/getProvince")
    public List<String> getProvince(){
        return  homeService.getProvince();
    }

    @PostMapping("/getDistrict")
    public List<String> getDistrict(@RequestBody Map<String, Object> provinceget) {
        String province=(String)provinceget.get("province");
        return homeService.getDistrict(province);
    }
    @PostMapping("/getPosition")
    public List<String> getPosition() {
        return homeService.getPosition();
    }

    @PostMapping("/getHux")
    public List<String> getHux() {
        return homeService.getHux();
    }

    @PostMapping("/getFitment")
    public List<String> getFitment() {
        return homeService.getFitment();
    }

    @PostMapping("/getType1")
    public List<String> getType1() {
        return homeService.getType1();
    }

    @PostMapping("/getYear")
    public List<String> getYear() {
        return homeService.getYear();
    }
    @PostMapping("/search")
    public List<House> search(@RequestBody SearchParams searchParams) {
        System.out.println(searchParams.getHux());
        return homeService.searchProjects(searchParams);
    }
}
