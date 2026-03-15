package com.grp.sptv.controller;

import com.grp.sptv.model.Houses;
import com.grp.sptv.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/houses")
public class HouseController {
    @Autowired
    private HouseService houseService;

    @GetMapping("/pagelist")
    public List<Houses> getAllHouses() {
        return houseService.getAllHouses();
    }
    @GetMapping("/bypdid")
    public List<Houses> getHousesByPdid(@RequestParam Integer pdid) {
        return houseService.getHousesByPdid(pdid);
    }
}
