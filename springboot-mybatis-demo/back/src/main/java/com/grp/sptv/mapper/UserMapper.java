package com.grp.sptv.mapper;

import com.grp.sptv.model.Suggestion;
import com.grp.sptv.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {
    void insertUser(User user);
    User selectUser(@Param("id") Long id);

    Integer upload(Suggestion suggestion);

    User login(@Param("sn") String sn, @Param("password") String password);

    Integer register(User user);

    List<User> findAllUsers();

    User findThisUser(@Param("sn") String sn,@Param("password") String password);

//    void updateUsername(@Param("id") Integer id,@Param("name") String name);
int updateUsername(@Param("id") Integer id, @Param("name") String name);

    int updatePassword(@Param("id") Integer userId,@Param("password") String newPassword);

    Integer getUserId(@Param("password") String oldPassword);
}
