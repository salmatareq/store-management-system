package com.example.demo.controller;

import com.example.demo.dto.request.QuantityRequest;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.Supplier;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.StockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @WebMvcTest بيشغّل StockController لوحده مع الـ validation و GlobalExceptionHandler بتاع التيم،
// من غير داتابيز. الـ StockService متعمول Mock.
@WebMvcTest(StockController.class)
class StockControllerTest {

    private static final String SELL = "/api/products/{id}/sell";
    private static final String RESTOCK = "/api/products/{id}/restock";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockService stockService;

    private static ProductResponse productWithStock(int stock) {
        Category category = new Category("Laptops");
        category.setId(1L);

        Supplier supplier = new Supplier("Delta Computers", "0482221111", "Shebin El Kom");
        supplier.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Lenovo IdeaPad 5");
        product.setPrice(32000);
        product.setStock(stock);
        product.setCategory(category);
        product.setSupplier(supplier);

        return new ProductResponse(product);
    }


    @Test
    @DisplayName("بيع ناجح: 200 والمخزون الجديد في الرد")
    void sellReturns200() throws Exception {
        given(stockService.sell(eq(1L), any(QuantityRequest.class))).willReturn(productWithStock(7));

        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Lenovo IdeaPad 5"))
                .andExpect(jsonPath("$.stock").value(7))
                .andExpect(jsonPath("$.categoryName").value("Laptops"))
                .andExpect(jsonPath("$.supplierName").value("Delta Computers"));

        verify(stockService).sell(eq(1L), any(QuantityRequest.class));
    }

    @Test
    @DisplayName("توريد ناجح: 200 والمخزون الجديد في الرد")
    void restockReturns200() throws Exception {
        given(stockService.restock(eq(1L), any(QuantityRequest.class))).willReturn(productWithStock(15));

        mockMvc.perform(post(RESTOCK, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(15));

        verify(stockService).restock(eq(1L), any(QuantityRequest.class));
    }

    @Test
    @DisplayName("الحدود المسموحة: 1 و1000 بيرجعوا 200")
    void boundariesOneAndThousandReturn200() throws Exception {
        given(stockService.sell(eq(1L), any(QuantityRequest.class))).willReturn(productWithStock(9));
        given(stockService.restock(eq(1L), any(QuantityRequest.class))).willReturn(productWithStock(1000));

        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1}"))
                .andExpect(status().isOk());

        mockMvc.perform(post(RESTOCK, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1000}"))
                .andExpect(status().isOk());
    }


    @Test
    @DisplayName("بيع أكتر من المتاح: 409")
    void sellMoreThanAvailableReturns409() throws Exception {
        given(stockService.sell(eq(1L), any(QuantityRequest.class)))
                .willThrow(new BusinessRuleException("cannot sell 999 of product 1: only 10 in stock"));

        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 999}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.path").value("/api/products/1/sell"))
                .andExpect(jsonPath("$.message").value(containsString("only 10 in stock")));
    }


    @Test
    @DisplayName("بيع منتج مش موجود: 404")
    void sellMissingProductReturns404() throws Exception {
        given(stockService.sell(eq(999999L), any(QuantityRequest.class)))
                .willThrow(new ResourceNotFoundException("no product with id 999999"));

        mockMvc.perform(post(SELL, 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("no product with id 999999")));
    }

    @Test
    @DisplayName("توريد منتج مش موجود: 404")
    void restockMissingProductReturns404() throws Exception {
        given(stockService.restock(eq(999999L), any(QuantityRequest.class)))
                .willThrow(new ResourceNotFoundException("no product with id 999999"));

        mockMvc.perform(post(RESTOCK, 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1}"))
                .andExpect(status().isNotFound());
    }


    @Test
    @DisplayName("كمية 0: 400 والخدمة ما بتتناداش")
    void quantityZeroReturns400() throws Exception {
        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.quantity").value("quantity must be at least 1"));

        verify(stockService, never()).sell(any(), any());
    }

    @Test
    @DisplayName("كمية 1001: 400")
    void quantityAboveMaxReturns400() throws Exception {
        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1001}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.quantity").value("quantity must be at most 1000"));

        verify(stockService, never()).sell(any(), any());
    }

    @Test
    @DisplayName("كمية سالبة: 400")
    void negativeQuantityReturns400() throws Exception {
        mockMvc.perform(post(RESTOCK, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": -5}"))
                .andExpect(status().isBadRequest());

        verify(stockService, never()).restock(any(), any());
    }

    @Test
    @DisplayName("quantity ناقصة من الـ JSON: 400")
    void missingQuantityReturns400() throws Exception {
        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.quantity").value("quantity is required"));

        verify(stockService, never()).sell(any(), any());
    }

    @Test
    @DisplayName("quantity = null: 400")
    void nullQuantityReturns400() throws Exception {
        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": null}"))
                .andExpect(status().isBadRequest());

        verify(stockService, never()).sell(any(), any());
    }

    @Test
    @DisplayName("id مش رقم: 400")
    void nonNumericIdReturns400() throws Exception {
        mockMvc.perform(post("/api/products/abc/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1}"))
                .andExpect(status().isBadRequest());

        verify(stockService, never()).sell(any(), any());
    }

    @Test
    @DisplayName("JSON تالف: 400")
    void brokenJsonReturns400() throws Exception {
        mockMvc.perform(post(SELL, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": }"))
                .andExpect(status().isBadRequest());
    }
}
