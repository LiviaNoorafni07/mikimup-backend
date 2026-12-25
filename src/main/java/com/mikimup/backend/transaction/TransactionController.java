package com.mikimup.backend.transaction;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction create(@RequestBody CreateTransactionRequest request) {
        return transactionService.createTransaction(request);
    }

    @GetMapping
    public List<Transaction> list() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/{id}")
    public Transaction detail(@PathVariable Integer id) {
        return transactionService.getById(id);
    }

    @PatchMapping("/{id}/confirm-payment")
    public Transaction confirmPayment(@PathVariable Integer id) {
        return transactionService.confirmPayment(id);
    }

    @PatchMapping("/{id}/cancel")
    public Transaction cancel(@PathVariable Integer id) {
        return transactionService.cancelTransaction(id);
    }
}
