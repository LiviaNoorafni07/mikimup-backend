/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.catalog;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stok")
@CrossOrigin(origins = "*")

/**
 *
 * @author USER
 */
public class StokController {

    private final StokRepository stokRepository;
    private final ProductRepository productRepository;

    public StokController(StokRepository stokRepository, ProductRepository productRepository) {
        this.stokRepository = stokRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Stok> getAll() {
        return stokRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Stok> setStok(@RequestBody Map<String, Integer> body) {
        Integer idProduct = body.get("idProduct");
        int jumlah = body.getOrDefault("jumlah", 0);
        int minimum = body.getOrDefault("minimum", 5);

        Product product = productRepository.findById(idProduct)
                .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan: " + idProduct));

        Stok stok = stokRepository.findByProduct_Id(idProduct).orElse(new Stok());
        stok.setProduct(product);
        stok.setJumlah(jumlah);
        stok.setMinimum(minimum);
        if (jumlah <= 0) {
            stok.setStatus("habis");
        } else if (jumlah <= minimum) {
            stok.setStatus("menipis");
        } else {
            stok.setStatus("tersedia");
        }

        return ResponseEntity.ok(stokRepository.save(stok));
    }
}
