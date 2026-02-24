package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.NoteMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteMapper noteMapper;

    public NoteService(NoteMapper noteMapper) {
        this.noteMapper = noteMapper;
    }

    public List<Note> getNotesByUserId(Integer userId) {
        return noteMapper.getNotesByUserId(userId);
    }

    public Note getNoteById(Integer noteId) {
        return noteMapper.getNoteById(noteId);
    }

    public boolean saveNote(Note note, Integer userId) {
        note.setUserId(userId);
        if (note.getNoteId() == null) {
            return noteMapper.insertNote(note) > 0;
        }

        Note existingNote = noteMapper.getNoteById(note.getNoteId());
        if (existingNote == null || !existingNote.getUserId().equals(userId)) {
            return false;
        }

        return noteMapper.updateNote(note) > 0;
    }

    public boolean deleteNote(Integer noteId, Integer userId) {
        return noteMapper.deleteNote(noteId, userId) > 0;
    }
}
