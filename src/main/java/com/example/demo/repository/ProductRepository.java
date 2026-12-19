package com.example.demo.repository;
import com.example.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
    boolean existsByCategory_Id(Long id);
    List<Product> findAllByCategory_Id(Long id);

    boolean existsBySupplier_Id(Long id);
    List<Product> findAllBySupplier_Id(Long id);
}
