/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.transaction;

/**
 *
 * @author USER
 */
public interface PaymentStrategy {

    boolean proses(double total, double bayar);

    String getPesan();
}
