package com.example.demo.repository;

import com.example.demo.model.l_table;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

public interface loan_add extends JpaRepository<l_table, Integer> {

    @Modifying 
    @Transactional 
    @Query (value = "insert into loan" + "(B_ID, M_ID, Date_Loaned, Due_date)"+
    "Values (:bookID, :memberID, CURDATE()," + "date_add(CURDATE(), interval 3 day))", nativeQuery = true)
    int createLoan(@Param("bookID") int bookID
                , @Param("memberID") int memberID);
    
}
//made this class for no reason apparently already made this method gonna keep it though cause im lazy or could use it later