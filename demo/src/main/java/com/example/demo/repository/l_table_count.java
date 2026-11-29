package com.example.demo.repository;

import com.example.demo.model.l_table;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.repository.query.Param;

public interface l_table_count extends JpaRepository<l_table, Integer>{

@Query("Select count(l.B_ID) from l_table l where l.B_ID = :id")
long countLoans(@Param("id") int id); //the reaosn where using long and not List<object> is because a count dosent come back as a list of objects but a long

@Modifying 
@Transactional 
@Query(value = "Insert into loan" + "(B_ID, M_ID, Date_loaned, Due_date)" + "Values (:bookId, :memberID, CURDATE()," + "date_add(CURDATE(), internal 3 day))", nativeQuery = true)
int createLoan(@Param("bookID") int bookID, @Param("memberID") int memberID);

}
