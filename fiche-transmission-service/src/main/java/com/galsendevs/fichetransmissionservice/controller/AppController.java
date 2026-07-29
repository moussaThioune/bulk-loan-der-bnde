package com.galsendevs.fichetransmissionservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
public class AppController {
    @GetMapping("/")
    public Object welcome() {
        var rep = new HashMap<String, Object>();
        var data = new HashMap<String, Object>();
        data.put("author", "Bamba CISSE");
        data.put("email", "ahmadou@galsendevs.com");
        rep.put("responseCode", "200");
        rep.put("data", data);
        return rep;
    }
}
