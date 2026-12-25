/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.transaction;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author USER
 */
public interface TransactionDetailRepository extends JpaRepository<TransactionDetail, Integer> {

    List<TransactionDetail> findByTransaction_IdTransaction(Integer idTransaction);
}
