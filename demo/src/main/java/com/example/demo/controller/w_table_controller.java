package com.example.demo.controller;

import com.example.demo.repository.waitlist_add;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController 
@RequestMapping("/api/w_table_controller")
public class w_table_controller {
    
private final waitlist_add repo;

private w_table_controller(waitlist_add repo){

    this.repo = repo;

}

@PostMapping
public ResponseEntity<Void> createReservation(

@RequestParam ("bookID") int bookID,
@RequestParam ("memberID") int memberID

){

int insert = repo.createReservation(bookID, memberID);

if(insert == 0){

    return ResponseEntity.badRequest().build();

}else{

   return ResponseEntity.ok().build();

}

}



}
