package com.example.demo.service;

import com.example.demo.dto.request.QuantityRequest;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductRepository productRepository;

    public StockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse sell(Long id, QuantityRequest request) {
        Product product = lockProduct(id);
        int quantity = request.quantity();
        if (quantity > product.getStock()) {
            throw new BusinessRuleException(
                    "cannot sell " + quantity + " of product " + id
                            + ": only " + product.getStock() + " in stock");
        }
        product.decreaseStock(quantity);
        return new ProductResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse restock(Long id, QuantityRequest request) {
        Product product = lockProduct(id);
        product.increaseStock(request.quantity());
        return new ProductResponse(productRepository.save(product));
    }

    // بنقفل صف المنتج قبل ما نقرأ المخزون، عشان طلبين في نفس اللحظة ما يبيعوش أكتر من المتاح
    private Product lockProduct(Long id) {
        return productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("no product with id " + id));
    }
}
