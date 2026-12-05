package com.moviesite.backend.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HomeController {

    /** GET / : serves the app's single page (static/index.html). */
    @GetMapping("/")
    public String index() {
        return "index.html";
    }


}
