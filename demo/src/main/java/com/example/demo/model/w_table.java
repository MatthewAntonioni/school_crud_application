package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate; //if you have a database entry that uses the date data type you need this or the server will crash

@Entity 
@Table (name = "reservation")
public class w_table {
    
    @Id //primary key
    private int ID;

    private int B_ID;
    private int M_ID;
    private LocalDate Date_reserved;
    private int S_ID;

}
