package com.mikimup.backend.transaction;

import com.mikimup.backend.catalog.Product;
import com.mikimup.backend.catalog.ProductRepository;
import com.mikimup.backend.catalog.Stok;
import com.mikimup.backend.catalog.StokRepository;
import com.mikimup.backend.transaction.TransactionController.CreateRequest;
import com.mikimup.backend.transaction.TransactionController.Response;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final ProductRepository productRepository;
    private final StokRepository stokRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionDetailRepository detailRepository;

    public TransactionService(
            ProductRepository productRepository,
            StokRepository stokRepository,
            TransactionRepository transactionRepository,
            TransactionDetailRepository detailRepository
    ) {
        this.productRepository = productRepository;
        this.stokRepository = stokRepository;
        this.transactionRepository = transactionRepository;
        this.detailRepository = detailRepository;
    }

    @Transactional
    public Response createTransaction(CreateRequest req) {
        if (req == null || req.items == null || req.items.isEmpty()) {
            throw new IllegalArgumentException("Keranjang belanjaan masih kosong!");
        }

        double total = 0;
        List<DetailDraft> drafts = new ArrayList<>();
        List<Stok> stokUpdates = new ArrayList<>();

        for (CreateRequest.Item item : req.items) {
            if (item.jumlah <= 0) {
                throw new IllegalArgumentException("Jumlah produk harus lebih dari 0!");
            }

            Long productId = Long.valueOf(item.idProduct);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan: " + productId));

            // TODO: samakan method di StokRepository (misal findByProductId / findByIdProduct)
            Stok stok = stokRepository.findById(productId)
                    .orElseThrow(() -> new IllegalStateException("Stok produk tidak ditemukan: " + productId));

            // TODO: samakan getter/setter Stok (misal getJumlah/getQuantity/getStock)
            int stokAwal = stok.getQuantity();
            if (stokAwal < item.jumlah) {
                throw new IllegalStateException("Stok tidak cukup untuk produk ID " + productId);
            }

            int sisa = stokAwal - item.jumlah;
            stok.setQuantity(sisa);
            stokUpdates.add(stok);

            // TODO: samakan getter Product (misal getHarga/getPrice, getNamaProduct/getName)
            double hargaSatuan = product.getPrice();
            double subtotal = hargaSatuan * item.jumlah;
            total += subtotal;

            drafts.add(new DetailDraft(productId, item.jumlah, subtotal));
        }

        String method = req.paymentMethod == null ? "CASH" : req.paymentMethod.trim().toUpperCase();
        PaymentStrategy strategy = "QRIS".equals(method) ? new QrisPayment() : new CashPayment();
        if (!strategy.proses(total, req.paidAmount)) {
            throw new IllegalArgumentException(strategy.getPesan());
        }

        double kembalian = "CASH".equals(method) ? Math.max(0, req.paidAmount - total) : 0;

        // TODO: pastikan StokRepository extends JpaRepository agar saveAll tersedia
        stokRepository.saveAll(stokUpdates);

        Transaction trx = new Transaction();
        // TODO: samakan setter Transaction (misal setTanggal/setCreatedAt, setTotalharga/setTotalPrice)
        trx.setStatus("selesai");
        Transaction savedTrx = transactionRepository.save(trx);

        for (DetailDraft draft : drafts) {
            TransactionDetail d = new TransactionDetail();
            // TODO: samakan setter TransactionDetail sesuai field entity JPA-mu
            detailRepository.save(d);
        }

        return new Response(1, "SUCCESS", strategy.getPesan(), total, kembalian);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<TransactionDetail> getDetailsByTransactionId(int idTransaction) {
        return detailRepository.findAll();
    }

    private record DetailDraft(Long productId, int jumlah, double subtotal) {

    }
}
