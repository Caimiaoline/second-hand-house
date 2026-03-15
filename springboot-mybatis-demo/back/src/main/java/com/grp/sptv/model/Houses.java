package com.grp.sptv.model;

import com.baomidou.mybatisplus.annotation.TableField;

public class Houses {
    private Integer idhouse;

    private String price;

    private String position;

    private String time;

    private String hux;

    private String area;

    private String towards;

    private String fitment;

    private String floor;

    private String year;

    private String type1;

    private String type2;

    @TableField("LLID")
    private Integer llid;

    @TableField("PDID")
    private Integer pdid;
    // Getter 和 Setter 方法
    public Integer getIdhouse() {
        return idhouse;
    }

    public void setIdhouse(Integer idhouse) {
        this.idhouse = idhouse;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getHux() {
        return hux;
    }

    public void setHux(String hux) {
        this.hux = hux;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getTowards() {
        return towards;
    }

    public void setTowards(String towards) {
        this.towards = towards;
    }

    public String getFitment() {
        return fitment;
    }

    public void setFitment(String fitment) {
        this.fitment = fitment;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getType1() {
        return type1;
    }

    public void setType1(String type1) {
        this.type1 = type1;
    }

    public String getType2() {
        return type2;
    }

    public void setType2(String type2) {
        this.type2 = type2;
    }

    public Integer getLlid() {
        return llid;
    }

    public void setLlid(Integer llid) {
        this.llid = llid;
    }

    public Integer getPdid() {
        return pdid;
    }

    public void setPdid(Integer pdid) {
        this.pdid = pdid;
    }



}
