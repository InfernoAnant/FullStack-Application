package com.admitflow.Monitor.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RestController
public class TestController {
    
    @RequestMapping("/")
    public ResponseEntity<Map<String,Object>> testHome(){
        Map<String,Object> response = new HashMap<>();
        response.put("status","success");
        response.put("code",200);
        response.put("message","server online");
        return ResponseEntity.ok(response);
    }
}
