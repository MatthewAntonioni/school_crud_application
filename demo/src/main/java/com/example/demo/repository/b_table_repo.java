package com.example.demo.repository;

import com.example.demo.model.b_table;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;


public interface b_table_repo extends JpaRepository<b_table, Integer>{
    
@Query("select b.ID, b.Title, b.Genre, b.Copies from b_table b ")
List<Object[]> findAllNames();

@Query("select b.ID, b.Title, b.Genre, b.Copies from b_table b where b.Title like concat('%', :search, '%')  ")
List<Object[]> searchBooks(@Param("search") String search);




}
