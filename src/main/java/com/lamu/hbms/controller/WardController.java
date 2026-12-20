package com.lamu.hbms.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lamu.hbms.model.Ward;
import com.lamu.hbms.service.WardService;

@RestController
@RequestMapping("api/wards")
public class WardController {
    private final WardService wardService;
    public WardController(WardService wardService){
        this.wardService = wardService;
    }
    
    @GetMapping
    public ResponseEntity<List<Ward>> getAllWards(){
        return ResponseEntity.ok(wardService.getAllWards());
    }
    
}
