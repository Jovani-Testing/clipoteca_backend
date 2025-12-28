package com.clipoteca.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/")
    public Map<String, Object> root() {
        return Map.of(
                "name", "clipoteca-backend",
                "status", "ok"
        );
    }
}
