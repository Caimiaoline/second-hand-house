package com.grp.sptv.model;

public class Suggestion {
    private Integer id;
    private String name;
    private String email;  // 请确保与数据库或使用场景一致
    private String suggestion;

    // Getter 和 Setter 方法

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {  // getter 方法
        return email;
    }

    public void setEmail(String email) {  // setter 方法
        this.email = email;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}
