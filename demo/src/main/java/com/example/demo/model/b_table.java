package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity 
@Table (name = "book")
public class b_table {
    
@Id
private int ID;

private String Title;
private String Genre;
private int P_ID;
private int Copies;

}
