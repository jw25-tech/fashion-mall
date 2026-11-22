package com.fashion.mall.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "redirect:/members/login";
    }

    @GetMapping(value="/main")
    public String main(){
        return "main";
    }
}
