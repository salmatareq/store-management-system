package com.example.demo.service;

import com.example.demo.dto.request.SupplierRequest;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.dto.response.SupplierResponse;
import com.example.demo.entity.Supplier;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(
            SupplierRepository supplierRepository,
            ProductRepository productRepository
    ) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    public List<SupplierResponse> getAllSuppliers() {
        return supplierRepository.findAll()
                .stream()
                .map(SupplierResponse::new)
                .toList();
    }

    public SupplierResponse getSupplierById(Long id) {
        Supplier supplier = findSupplierOrThrow(id);
        return new SupplierResponse(supplier);
    }

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        String name = request.getName().trim();
        String city = request.getCity().trim();
        String phone = normalizePhone(request.getPhone());

        if (supplierRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Supplier name already exists");
        }

        Supplier supplier = new Supplier(name, phone, city);
        Supplier saved = supplierRepository.save(supplier);
        return new SupplierResponse(saved);
    }

    @Transactional
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = findSupplierOrThrow(id);
        String name = request.getName().trim();
        String city = request.getCity().trim();
        String phone = normalizePhone(request.getPhone());

        if (supplierRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Supplier name already exists");
        }

        supplier.setName(name);
        supplier.setPhone(phone);
        supplier.setCity(city);
        Supplier updated = supplierRepository.save(supplier);
        return new SupplierResponse(updated);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        Supplier supplier = findSupplierOrThrow(id);
        if (productRepository.existsBySupplier_Id(id)) {
            throw new BusinessRuleException("Cannot delete supplier because it has products");
        }
        supplierRepository.delete(supplier);
    }

    public List<ProductResponse> getProductsBySupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier with id " + id + " not found");
        }
        return productRepository.findAllBySupplier_Id(id)
                .stream()
                .map(ProductResponse::new)
                .toList();
    }

    private Supplier findSupplierOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier with id " + id + " not found"));
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }
}