
package com.quizapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Main homepage
    @GetMapping("/")
    public String home() {
        return "index";
    }

}
