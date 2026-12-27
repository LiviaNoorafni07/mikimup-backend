/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mikimup.backend.catalog;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product")
    private Integer id;

    @JsonAlias({"nama_product", "namaProduct"})
    @Column(name = "nama_product", length = 100, nullable = false)
    private String name;

    @JsonAlias({"harga"})
    @Column(name = "harga", precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @JsonAlias({"kategori", "category"})
    @Column(name = "kategori", length = 50, nullable = false)
    private String kategori = "Umum";

    public Product() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }
}
