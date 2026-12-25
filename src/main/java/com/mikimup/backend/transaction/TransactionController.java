/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.transaction;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
/**
 *
 * @author USER
 */

public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response create(@RequestBody CreateRequest request) {
        return transactionService.createTransaction(request);
    }

    @GetMapping
    public List<Transaction> getAll() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/{id}/details")
    public List<TransactionDetail> getDetails(@PathVariable int id) {
        return transactionService.getDetailsByTransactionId(id);
    }

    public static class CreateRequest {

        public String paymentMethod; // "CASH" atau "QRIS"
        public double paidAmount;
        public List<Item> items;

        public static class Item {

            public int idProduct;
            public int jumlah;
        }
    }

    public static class Response {

        public int idTransaction;
        public String status;
        public String message;
        public double totalharga;
        public double kembalian;

        public Response(int idTransaction, String status, String message, double totalharga, double kembalian) {
            this.idTransaction = idTransaction;
            this.status = status;
            this.message = message;
            this.totalharga = totalharga;
            this.kembalian = kembalian;
        }
    }
}
