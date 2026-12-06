package com.example.demo.repository;

import com.example.demo.model.b_table;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;


public interface b_table_repo extends JpaRepository<b_table, Integer>{
    
@Query(value = "SELECT b.ID, b.Title, b.Genre, b.Copies, a.Name " +
       "FROM b_table b " +
       "JOIN book_author ba ON b.ID = ba.B_ID " +
       "JOIN author a ON ba.A_ID = a.ID",
       nativeQuery = true)
List<Object[]> findAllNames();

@Query(value = "SELECT b.ID, b.Title, b.Genre, b.Copies, a.Name " +
       "FROM b_table b " +
       "JOIN book_author ba ON b.ID = ba.B_ID " +
       "JOIN author a ON ba.A_ID = a.ID " +
       "WHERE b.Title LIKE CONCAT('%', :search, '%')",
       nativeQuery = true)
List<Object[]> searchBooks(@Param("search") String search);




}
