package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.Note;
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
public interface NoteMapper {

    @Select("SELECT noteid, notetitle, notedescription, userid FROM NOTES WHERE userid = #{userId}")
    @Results({
            @Result(column = "noteid", property = "noteId"),
            @Result(column = "notetitle", property = "noteTitle"),
            @Result(column = "notedescription", property = "noteDescription"),
            @Result(column = "userid", property = "userId")
    })
    List<Note> getNotesByUserId(Integer userId);

    @Select("SELECT noteid, notetitle, notedescription, userid FROM NOTES WHERE noteid = #{noteId}")
    @Results({
            @Result(column = "noteid", property = "noteId"),
            @Result(column = "notetitle", property = "noteTitle"),
            @Result(column = "notedescription", property = "noteDescription"),
            @Result(column = "userid", property = "userId")
    })
    Note getNoteById(Integer noteId);

    @Insert("INSERT INTO NOTES (notetitle, notedescription, userid) VALUES (#{noteTitle}, #{noteDescription}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "noteId", keyColumn = "noteid")
    Integer insertNote(Note note);

    @Update("UPDATE NOTES SET notetitle = #{noteTitle}, notedescription = #{noteDescription} WHERE noteid = #{noteId} AND userid = #{userId}")
    Integer updateNote(Note note);

    @Delete("DELETE FROM NOTES WHERE noteid = #{noteId} AND userid = #{userId}")
    Integer deleteNote(@Param("noteId") Integer noteId, @Param("userId") Integer userId);
}
