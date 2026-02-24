package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("SELECT userid, username, salt, password, firstname, lastname FROM USERS WHERE username = #{username}")
    @Results({
            @Result(column = "userid", property = "userId"),
            @Result(column = "firstname", property = "firstName"),
            @Result(column = "lastname", property = "lastName")
    })
    User getUser(String username);

    @Select("SELECT userid FROM USERS WHERE username = #{username}")
    Integer getUserId(String username);

    @Insert("INSERT INTO USERS (username, salt, password, firstname, lastname) VALUES (#{username}, #{salt}, #{password}, #{firstName}, #{lastName})")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "userid")
    Integer insertUser(User user);
}
