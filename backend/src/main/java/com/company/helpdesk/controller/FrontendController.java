package com.company.helpdesk.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * On AWS the React app is inside the jar. These are React pages, not files, so opening or refreshing
 * one returns index.html and React Router shows the right page. Add new React routes here too.
 */
@Controller
public class FrontendController {

    @GetMapping({"/tickets", "/tickets/new", "/tickets/{id}", "/users"})
    public String reactPage() {
        return "forward:/index.html";
    }
}
