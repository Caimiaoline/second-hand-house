package com.grp.sptv.model;

public class Pd {
    private Integer pdid; // pdid 字段
    private String province; // 省份
    private String district; // 区域

    // Getters and Setters
    public Integer getPdid() {
        return pdid;
    }

    public void setPdid(Integer pdid) {
        this.pdid = pdid;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }
}
