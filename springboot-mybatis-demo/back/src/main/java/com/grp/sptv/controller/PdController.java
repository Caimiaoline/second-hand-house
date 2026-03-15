package com.grp.sptv.controller;

import com.grp.sptv.model.Pd;
import com.grp.sptv.service.PdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pd")
public class PdController {
    @Autowired
    private PdService pdService;

    @GetMapping("/options")
    public List<Pd> getAllPdOptions() {
        return pdService.getAllPdOptions();
    }
    @GetMapping("/getPdidByDistrict")
    public String getPdidByDistrict(@RequestParam String district) {
        Integer pdid = pdService.getPdidByDistrict(district);
        if (pdid != null) {
            return "{\"pdid\": " + pdid + "}";
        } else {
            return "{\"error\": \"District not found\"}";
        }
    }
}
