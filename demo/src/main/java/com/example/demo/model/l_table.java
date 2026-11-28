package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity 
@Table (name = "loan")
public class l_table {
    
@Id 
private int ID;

private int B_ID;
private int M_ID;
private int S_ID;
private LocalDate Date_loaned;
private LocalDate Due_date;
private LocalDate Date_returned;

}
