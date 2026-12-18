package com.example.demo.dto.response;
import com.example.demo.entity.Product;

public class ProductResponse {
    private Long id;
    private String name;
    private Integer price;
    private Integer stock;
    private Long categoryId;
    private String categoryName;
    private Long supplierId;
    private String supplierName;

    public ProductResponse(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.price = product.getPrice();
        this.stock = product.getStock();
        this.categoryId = product.getCategory().getId();
        this.categoryName = product.getCategory().getName();
        this.supplierId = product.getSupplier().getId();
        this.supplierName = product.getSupplier().getName();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }
}