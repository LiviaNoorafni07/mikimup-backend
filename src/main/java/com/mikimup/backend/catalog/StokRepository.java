/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.catalog;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author USER
 */
public interface StokRepository extends JpaRepository<Stok, Integer> {

    Optional<Stok> findByProduct_Id(Integer productId);

    Optional<Stok> findByProductId(Long productId);
}
