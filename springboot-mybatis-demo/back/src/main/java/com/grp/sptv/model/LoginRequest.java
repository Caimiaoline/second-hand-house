package com.grp.sptv.model;

public class LoginRequest {
    private Integer id;
    private String name;
    private String sn;
    private String password;

    // Getter 和 Setter
    public Integer getId() {
        return id;
    }
    public String getname() {
        return name;
    }

    public void setUsername(String username) {
        this.name = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getsn() {
        return sn;
    }
}
