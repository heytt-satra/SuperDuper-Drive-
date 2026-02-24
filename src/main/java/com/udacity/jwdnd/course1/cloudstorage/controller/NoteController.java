package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import com.udacity.jwdnd.course1.cloudstorage.services.NoteService;
import com.udacity.jwdnd.course1.cloudstorage.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NoteController {

    private final NoteService noteService;
    private final UserService userService;

    public NoteController(NoteService noteService, UserService userService) {
        this.noteService = noteService;
        this.userService = userService;
    }

    @PostMapping("/note")
    public String upsertNote(Note note,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());
        boolean saved = noteService.saveNote(note, userId);

        if (!saved) {
            return redirectToResult(false, "Unable to save note.", "notes", redirectAttributes);
        }

        return redirectToResult(true, "Note saved successfully.", "notes", redirectAttributes);
    }

    @GetMapping("/note/delete/{noteId}")
    public String deleteNote(@PathVariable Integer noteId,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());
        boolean deleted = noteService.deleteNote(noteId, userId);

        if (!deleted) {
            return redirectToResult(false, "Unable to delete note.", "notes", redirectAttributes);
        }

        return redirectToResult(true, "Note deleted successfully.", "notes", redirectAttributes);
    }

    private String redirectToResult(boolean success, String message, String tab, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("success", success);
        redirectAttributes.addAttribute("message", message);
        redirectAttributes.addAttribute("tab", tab);
        return "redirect:/result";
    }
}
