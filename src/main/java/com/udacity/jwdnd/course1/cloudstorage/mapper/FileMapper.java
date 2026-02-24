package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.FileRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FileMapper {

    @Select("SELECT fileid, filename, contenttype, filesize, userid, filedata FROM FILES WHERE userid = #{userId}")
    @Results({
            @Result(column = "fileid", property = "fileId"),
            @Result(column = "userid", property = "userId")
    })
    List<FileRecord> getFilesByUserId(Integer userId);

    @Select("SELECT fileid, filename, contenttype, filesize, userid, filedata FROM FILES WHERE fileid = #{fileId}")
    @Results({
            @Result(column = "fileid", property = "fileId"),
            @Result(column = "userid", property = "userId")
    })
    FileRecord getFileById(Integer fileId);

    @Select("SELECT fileid, filename, contenttype, filesize, userid, filedata FROM FILES WHERE filename = #{filename} AND userid = #{userId}")
    @Results({
            @Result(column = "fileid", property = "fileId"),
            @Result(column = "userid", property = "userId")
    })
    FileRecord getFileByNameAndUserId(@Param("filename") String filename, @Param("userId") Integer userId);

    @Insert("INSERT INTO FILES (filename, contenttype, filesize, userid, filedata) VALUES (#{filename}, #{contenttype}, #{filesize}, #{userId}, #{filedata})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId", keyColumn = "fileid")
    Integer insertFile(FileRecord fileRecord);

    @Delete("DELETE FROM FILES WHERE fileid = #{fileId} AND userid = #{userId}")
    Integer deleteFile(@Param("fileId") Integer fileId, @Param("userId") Integer userId);
}
