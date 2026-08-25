package com.project.code.Repo;

import com.project.code.Model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    // 1. Recupera una tienda por su ID regresando el objeto Store directamente
    Store findById(Long id);

    // 2. Recupera tiendas cuyo nombre contenga una subcadena dada.
    
    @Query("SELECT s FROM Store s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :pname, '%'))")
    List<Store> findBySubName(@Param("pname") String pname);
}
