CREATE DATABASE IF NOT EXISTS mikimup;
USE mikimup;

CREATE TABLE IF NOT EXISTS product (
    id_product INT NOT NULL AUTO_INCREMENT,
    nama_product VARCHAR(100) NOT NULL,
    harga DECIMAL(10,2) NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_product)
);

CREATE TABLE IF NOT EXISTS stok (
    id_stok INT NOT NULL AUTO_INCREMENT,
    id_product INT NOT NULL,
    jumlah INT NOT NULL DEFAULT 0,
    minimum INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'tersedia',
    PRIMARY KEY (id_stok),
    CONSTRAINT uq_stok_product UNIQUE (id_product),
    CONSTRAINT fk_stok_product FOREIGN KEY (id_product) REFERENCES product(id_product)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS `transaction` (
    id_transaction INT NOT NULL AUTO_INCREMENT,
    tanggal DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    total_harga DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    PRIMARY KEY (id_transaction)
);

CREATE TABLE IF NOT EXISTS transaction_detail (
    id_detail INT NOT NULL AUTO_INCREMENT,
    id_transaction INT NOT NULL,
    id_product INT NOT NULL,
    jumlah INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_detail),
    CONSTRAINT fk_detail_transaction FOREIGN KEY (id_transaction) REFERENCES `transaction`(id_transaction)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detail_product FOREIGN KEY (id_product) REFERENCES product(id_product)
        ON DELETE RESTRICT ON UPDATE CASCADE
);