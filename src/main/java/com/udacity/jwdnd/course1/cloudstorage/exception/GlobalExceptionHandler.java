package com.udacity.jwdnd.course1.cloudstorage.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSizeExceeded(MaxUploadSizeExceededException exception,
                                              RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("success", false);
        redirectAttributes.addAttribute("message", "File upload failed. Maximum supported size is 1MB.");
        redirectAttributes.addAttribute("tab", "files");
        return "redirect:/result";
    }

    @ExceptionHandler(MultipartException.class)
    public String handleMultipartException(MultipartException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("success", false);
        redirectAttributes.addAttribute("message", "File upload failed. Maximum supported size is 1MB.");
        redirectAttributes.addAttribute("tab", "files");
        return "redirect:/result";
    }
}
