package com.grp.sptv.model;

public class PredictParm {
    private String price = "100";
    private String area;
    private String towards;
    private String fitment;
    private String floor;
    private String type1;
    private String type2;
    private String longitude;
    private String latitude;
    private String room;
    private String hall;
    private String floor_type;
    private String province;
    private String city;
    private String specificAddress;
    private String ai_type;

    // Getters and Setters
    public String getAi_type() {
        return ai_type;
    }

    public void setAi_type(String aiType) {
        this.ai_type = aiType;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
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

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getHall() {
        return hall;
    }

    public void setHall(String hall) {
        this.hall = hall;
    }

    public String getFloor_type() {
        return floor_type;
    }

    public void setFloor_type(String floor_type) {
        this.floor_type = floor_type;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getSpecificAddress() {
        return specificAddress;
    }

    public void setSpecificAddress(String specificAddress) {
        this.specificAddress = specificAddress;
    }

    @Override
    public String toString() {
        return "数据:" +
                "省份='" + province + '\'' +
                ", 城市='" + city + '\'' +
                ", 具体位置='" + specificAddress + '\'' +
                ", 面积='" + area + '\'' +
                ", 朝向='" + towards + '\'' +
                ", 装修='" + fitment + '\'' +
                ", 总楼层数='" + floor + '\'' +
                ", 房屋类型='" + type1 + '\'' +
                ", 别墅类型='" + type2 + '\'' +
                ", 房间数='" + room + '\'' +
                ", 厅数='" + hall + '\'' +
                ", 楼层信息='" + floor_type + '\'' +
                '}';
    }
}
