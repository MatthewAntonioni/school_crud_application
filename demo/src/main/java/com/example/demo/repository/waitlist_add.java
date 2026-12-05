package com.example.demo.repository;

import com.example.demo.model.w_table;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

public interface waitlist_add extends JpaRepository<w_table, Integer> {

@Modifying 
@Transactional 
@Query(value = "insert into reservation" + "(B_ID, M_ID, Date_reserved)" + "values (:bookID, :memberID, CURDATE())", nativeQuery = true)
int createReservation (@Param("bookID") int bookID,
                        @Param("memberID") int memberID);
    
}
