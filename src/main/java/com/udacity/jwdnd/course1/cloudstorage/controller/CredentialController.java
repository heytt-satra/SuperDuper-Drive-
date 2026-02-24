package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import com.udacity.jwdnd.course1.cloudstorage.services.CredentialService;
import com.udacity.jwdnd.course1.cloudstorage.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CredentialController {

    private final CredentialService credentialService;
    private final UserService userService;

    public CredentialController(CredentialService credentialService, UserService userService) {
        this.credentialService = credentialService;
        this.userService = userService;
    }

    @PostMapping("/credential")
    public String upsertCredential(Credential credential,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());
        boolean saved = credentialService.saveCredential(credential, userId);

        if (!saved) {
            return redirectToResult(false, "Unable to save credential.", "credentials", redirectAttributes);
        }

        return redirectToResult(true, "Credential saved successfully.", "credentials", redirectAttributes);
    }

    @GetMapping("/credential/delete/{credentialId}")
    public String deleteCredential(@PathVariable Integer credentialId,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());
        boolean deleted = credentialService.deleteCredential(credentialId, userId);

        if (!deleted) {
            return redirectToResult(false, "Unable to delete credential.", "credentials", redirectAttributes);
        }

        return redirectToResult(true, "Credential deleted successfully.", "credentials", redirectAttributes);
    }

    private String redirectToResult(boolean success, String message, String tab, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("success", success);
        redirectAttributes.addAttribute("message", message);
        redirectAttributes.addAttribute("tab", tab);
        return "redirect:/result";
    }
}
