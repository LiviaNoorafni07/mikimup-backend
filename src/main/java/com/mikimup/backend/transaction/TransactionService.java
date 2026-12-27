package com.mikimup.backend.transaction;

import com.mikimup.backend.catalog.Product;
import com.mikimup.backend.catalog.ProductRepository;
import com.mikimup.backend.catalog.Stok;
import com.mikimup.backend.catalog.StokRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionDetailRepository detailRepository;
    private final ProductRepository productRepository;
    private final StokRepository stokRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            TransactionDetailRepository detailRepository,
            ProductRepository productRepository,
            StokRepository stokRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.detailRepository = detailRepository;
        this.productRepository = productRepository;
        this.stokRepository = stokRepository;
    }

    @Transactional
    public Transaction createTransaction(CreateTransactionRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Item transaksi tidak boleh kosong");
        }

        Transaction tx = new Transaction();
        tx.setTanggal(LocalDateTime.now());
        tx.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;

        for (CreateTransactionRequest.ItemRequest item : request.getItems()) {
            if (item.getIdProduct() == null || item.getJumlah() == null || item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Produk atau jumlah tidak valid");
            }

            Product product = productRepository.findById(item.getIdProduct())
                    .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan: " + item.getIdProduct()));

            Stok stok = stokRepository.findByProduct_Id(item.getIdProduct())
                    .orElseThrow(() -> new IllegalArgumentException("Data stok tidak ditemukan untuk produk: " + item.getIdProduct()));

            if (stok.getJumlah() < item.getJumlah()) {
                throw new IllegalStateException("Stok tidak mencukupi untuk produk ID: " + item.getIdProduct());
            }

            BigDecimal hargaSatuan = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
            BigDecimal subtotal = hargaSatuan.multiply(BigDecimal.valueOf(item.getJumlah()));

            TransactionDetail detail = new TransactionDetail();
            detail.setIdProduct(item.getIdProduct());
            detail.setJumlah(item.getJumlah());
            detail.setSubtotal(subtotal);
            tx.addDetail(detail);

            total = total.add(subtotal);
        }

        tx.setTotalHarga(total);
        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction confirmPayment(Integer idTransaction) {
        Transaction tx = transactionRepository.findById(idTransaction)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan: " + idTransaction));

        if ("PAID".equalsIgnoreCase(tx.getStatus())) {
            throw new IllegalStateException("Transaksi sudah dibayar (konfirmasi ulang ditolak)");
        }
        if ("CANCELLED".equalsIgnoreCase(tx.getStatus())) {
            throw new IllegalStateException("Transaksi yang dibatalkan tidak dapat dikonfirmasi");
        }

        List<TransactionDetail> details = detailRepository.findByTransaction_IdTransaction(idTransaction);
        for (TransactionDetail d : details) {
            Integer productId = d.getIdProduct();
            Stok stok = stokRepository.findByProduct_Id(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Stok tidak ditemukan untuk produk: " + d.getIdProduct()));

            int sisa = stok.getJumlah() - d.getJumlah();
            if (sisa < 0) {
                throw new IllegalStateException("Stok tidak mencukupi saat konfirmasi produk ID: " + d.getIdProduct());
            }

            stok.setJumlah(sisa);
            if (sisa == 0) {
                stok.setStatus("habis");
            } else if (sisa <= stok.getMinimum()) {
                stok.setStatus("menipis");
            } else {
                stok.setStatus("tersedia");
            }
            stokRepository.save(stok);
        }

        tx.setStatus("PAID");
        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction cancelTransaction(Integer idTransaction) {
        Transaction tx = transactionRepository.findById(idTransaction)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan: " + idTransaction));

        if ("PAID".equalsIgnoreCase(tx.getStatus()) || "COMPLETED".equalsIgnoreCase(tx.getStatus())) {
            throw new IllegalStateException("Transaksi yang sudah dibayar/selesai tidak dapat dibatalkan");
        }

        tx.setStatus("CANCELLED");
        return transactionRepository.save(tx);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTanggalDesc();
    }

    @Transactional(readOnly = true)
    public Transaction getById(Integer idTransaction) {
        return transactionRepository.findById(idTransaction)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan: " + idTransaction));
    }
}
