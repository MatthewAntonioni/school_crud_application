package com.example.demo.controller;

import com.example.demo.repository.b_table_repo;

import jakarta.persistence.Entity;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController 
@RequestMapping("/api/b_Table")
public class b_table_controller {
    
private final b_table_repo repo;

public b_table_controller(b_table_repo repo){

    this.repo = repo;

}

    @GetMapping
    public List<Object[]>getBooks(){

        return repo.findAllNames();

    }

    @GetMapping("/search")
    public List<Object[]>searchBooks(

        @RequestParam("search") String search 
    ){
        return repo.searchBooks(search);

    } 

}
