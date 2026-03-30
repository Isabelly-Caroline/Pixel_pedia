package br.com.bibliotecagames.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/home")
public class HomeController {

    @GetMapping
    public String home()     {
        return "home/index";
    }

    @GetMapping("/admin")
    public String admin()     {
        return "home/home-adm";
    }
}