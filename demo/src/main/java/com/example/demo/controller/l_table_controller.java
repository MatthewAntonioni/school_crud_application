package com.example.demo.controller;

import com.example.demo.repository.l_table_count;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController 
@RequestMapping ("/api/l_table")
public class l_table_controller {
    
private final l_table_count repo;

public l_table_controller(l_table_count repo){

    this.repo = repo;

}

    @GetMapping 
    public long countLoans(@PathVariable int id){

        return repo.countLoans(id);

    }


}
