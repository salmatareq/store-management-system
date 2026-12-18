package com.example.demo.dto.response;

public class CategoryResponse {

    private Long id;
    private String name;
    private long productCount;
    private long inventoryValue;



    public CategoryResponse() {
    }

    public CategoryResponse(Long id, String name, long productCount, long inventoryValue) {
        this.id = id;
        this.name = name;
        this.productCount = productCount;
        this.inventoryValue = inventoryValue;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }

    public long getInventoryValue() {
        return inventoryValue;
    }

    public void setInventoryValue(long inventoryValue) {
        this.inventoryValue = inventoryValue;
    }
}
