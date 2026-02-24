package com.udacity.jwdnd.course1.cloudstorage.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ResultController {

    @GetMapping("/result")
    public String resultView(@RequestParam(name = "success", defaultValue = "false") boolean success,
                             @RequestParam(name = "message", defaultValue = "") String message,
                             @RequestParam(name = "tab", defaultValue = "files") String tab,
                             Model model) {
        model.addAttribute("success", success);
        model.addAttribute("message", message);
        model.addAttribute("tab", tab);
        return "result";
    }
}
