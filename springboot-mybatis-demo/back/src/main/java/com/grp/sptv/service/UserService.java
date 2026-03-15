package com.grp.sptv.service;

import com.grp.sptv.mapper.UserMapper;
import com.grp.sptv.model.Suggestion;
import com.grp.sptv.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Transactional
    public void addUser(User user) {
        userMapper.insertUser(user);
    }

    public User getUser(Long id) {
        return userMapper.selectUser(id);
    }

    public Boolean upload(Suggestion suggestion) {
        Integer result = userMapper.upload(suggestion);
        return result != null && result > 0;
    }

    public User login(User user) {
        return userMapper.login(user.getSn(), user.getPassword());
    }

    public Boolean register(User user) {
        Integer result = userMapper.register(user);
        return result != null && result > 0;
    }

    // UserService.java 新增方法
    public List<User> getAllUsers() {
        return userMapper.findAllUsers();
    }

    public User authenticateUser(String sn, String password) {
        return userMapper.findThisUser(sn,password);
    }

//    public User updateUsername(Integer id, String name) {
//         userMapper.updateUsername(id,name);
//        return null;
//    }
public boolean updateUsername(Integer id, String name) {
    // 调用 Mapper 更新用户名
    int rowsAffected = userMapper.updateUsername(id, name);
    return rowsAffected > 0;
}

    public boolean updatePassword(Integer userId, String newPassword) {
        int rowsAffected = userMapper.updatePassword(userId, newPassword);
        return rowsAffected > 0;
    }

    public Integer getUserId(String oldPassword) {
        return userMapper.getUserId(oldPassword);
    }
}
