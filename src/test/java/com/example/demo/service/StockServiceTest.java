package com.example.demo.service;

import com.example.demo.dto.request.QuantityRequest;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.Supplier;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// اختبار StockService لوحده: مفيش Spring ومفيش داتابيز، الريبو متعمول Mock.
@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private StockService stockService;

    private Product product;

    // Product و Category و Supplier بقوا بتوع التيم، فبنبنيهم بالـ setters بتاعتهم
    private static Category category() {
        Category category = new Category("Laptops");
        category.setId(1L);
        return category;
    }

    private static Supplier supplier() {
        Supplier supplier = new Supplier("Delta Computers", "0482221111", "Shebin El Kom");
        supplier.setId(1L);
        return supplier;
    }

    private static Product productWithStock(int stock) {
        Product product = new Product();
        product.setId(1L);
        product.setName("Lenovo IdeaPad 5");
        product.setPrice(32000);
        product.setStock(stock);
        product.setCategory(category());
        product.setSupplier(supplier());
        return product;
    }

    @BeforeEach
    void setUp() {
        product = productWithStock(10);
    }


    @Test
    @DisplayName("بيع 3 من مخزون 10: المخزون يبقى 7 والرد يرجع 7")
    void sellDecreasesStock() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.sell(1L, new QuantityRequest(3));

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStock()).isEqualTo(7);
        assertThat(product.getStock()).isEqualTo(7);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("بيع المخزون كله (10 من 10): المخزون يبقى صفر")
    void sellAllStockLeavesZero() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.sell(1L, new QuantityRequest(10));

        assertThat(result.getStock()).isZero();
        assertThat(product.getStock()).isZero();
    }

    @Test
    @DisplayName("الحد الأدنى للبيع 1: مسموح")
    void sellOneIsAllowed() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.sell(1L, new QuantityRequest(1));

        assertThat(result.getStock()).isEqualTo(9);
    }

    @Test
    @DisplayName("بيع أكتر من المتاح: BusinessRuleException والمخزون ما يتغيرش")
    void sellMoreThanAvailableThrowsInsufficientStock() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> stockService.sell(1L, new QuantityRequest(11)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("only 10 in stock");

        assertThat(product.getStock()).isEqualTo(10);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("بيع من مخزون صفر: BusinessRuleException")
    void sellWhenStockIsZeroThrowsInsufficientStock() {
        Product emptyProduct = productWithStock(0);
        when(productRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(emptyProduct));

        assertThatThrownBy(() -> stockService.sell(2L, new QuantityRequest(1)))
                .isInstanceOf(BusinessRuleException.class);

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("بيع منتج مش موجود: ResourceNotFoundException")
    void sellMissingProductThrowsProductNotFound() {
        when(productRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockService.sell(99L, new QuantityRequest(1)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("no product with id 99");

        verify(productRepository, never()).save(any(Product.class));
    }


    @Test
    @DisplayName("توريد 5 على مخزون 10: المخزون يبقى 15")
    void restockIncreasesStock() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.restock(1L, new QuantityRequest(5));

        assertThat(result.getStock()).isEqualTo(15);
        assertThat(product.getStock()).isEqualTo(15);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("الحد الأدنى للتوريد 1: مسموح")
    void restockOneIsAllowed() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.restock(1L, new QuantityRequest(1));

        assertThat(result.getStock()).isEqualTo(11);
    }

    @Test
    @DisplayName("الحد الأقصى للتوريد 1000: مسموح")
    void restockMaxQuantityIsAllowed() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

        ProductResponse result = stockService.restock(1L, new QuantityRequest(1000));

        assertThat(result.getStock()).isEqualTo(1010);
    }

    @Test
    @DisplayName("توريد منتج مش موجود: ResourceNotFoundException")
    void restockMissingProductThrowsProductNotFound() {
        when(productRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockService.restock(99L, new QuantityRequest(5)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productRepository, never()).save(any(Product.class));
    }
}
