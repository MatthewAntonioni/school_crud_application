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

    @GetMapping("/{id}") //done when recieves a post request from requester
    public long countLoans(@PathVariable("id") int id){

        return repo.countLoans(id);

    }

@PostMapping("/create") //done when recieves a post request from requester
public ResponseEntity<Void> createLoan(

@RequestParam("bookID") int bookID, //grabs "bookID" and "memberID" from the requester
@RequestParam("memberID") int memberID

){

    int inserted = repo.createLoan(bookID, memberID); //this actually calls creatloan and inserts the data into the database

    if(inserted == 0){

        return ResponseEntity.badRequest().build(); //if dosent work

    }

    return ResponseEntity.ok().build(); //if works
}

@GetMapping("/show")
public List<Object[]> loanShow(){

return repo.findAllNames();

}

@PostMapping("/return")
public ResponseEntity<Void> returned(

@RequestParam("loanID") int loanID 

){

int changed = repo.returned(loanID);

if(changed == 0){

return ResponseEntity.badRequest().build();

}else{}

return ResponseEntity.ok().build();

}

@GetMapping("/search")
    public List<Object[]>searchLoan(

        @RequestParam("search") String search 
    ){
        return repo.searchLoan(search);

    } 

} 


