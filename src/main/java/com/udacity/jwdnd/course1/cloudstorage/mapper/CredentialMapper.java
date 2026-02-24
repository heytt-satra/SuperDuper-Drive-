package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CredentialMapper {

    @Select("SELECT credentialid, url, username, credentialkey, password, userid FROM CREDENTIALS WHERE userid = #{userId}")
    @Results({
            @Result(column = "credentialid", property = "credentialId"),
            @Result(column = "credentialkey", property = "key"),
            @Result(column = "userid", property = "userId")
    })
    List<Credential> getCredentialsByUserId(Integer userId);

    @Select("SELECT credentialid, url, username, credentialkey, password, userid FROM CREDENTIALS WHERE credentialid = #{credentialId}")
    @Results({
            @Result(column = "credentialid", property = "credentialId"),
            @Result(column = "credentialkey", property = "key"),
            @Result(column = "userid", property = "userId")
    })
    Credential getCredentialById(Integer credentialId);

    @Insert("INSERT INTO CREDENTIALS (url, username, credentialkey, password, userid) VALUES (#{url}, #{username}, #{key}, #{password}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "credentialId", keyColumn = "credentialid")
    Integer insertCredential(Credential credential);

    @Update("UPDATE CREDENTIALS SET url = #{url}, username = #{username}, credentialkey = #{key}, password = #{password} WHERE credentialid = #{credentialId} AND userid = #{userId}")
    Integer updateCredential(Credential credential);

    @Delete("DELETE FROM CREDENTIALS WHERE credentialid = #{credentialId} AND userid = #{userId}")
    Integer deleteCredential(@Param("credentialId") Integer credentialId, @Param("userId") Integer userId);
}
