package smartsupport.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the web app for its own page addresses, so reloading a page works. */
@Controller
public class WebAppController {

    @GetMapping({"/login", "/register", "/chat", "/chat/{id}", "/chats", "/prompts"})
    public String page() {
        return "forward:/index.html";
    }
}
