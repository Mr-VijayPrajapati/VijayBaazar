
package com.prajapati.vijaybaazar.controller;

import com.prajapati.vijaybaazar.dto.ProductDTO;
import com.prajapati.vijaybaazar.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDTO> addProduct(@RequestBody ProductDTO dto){ return ResponseEntity.ok(productService.addProduct(dto)); }
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAll(){ return ResponseEntity.ok(productService.getAllProducts()); }
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getById(@PathVariable Long id){ return ResponseEntity.ok(productService.getProductById(id)); }
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> update(@PathVariable Long id, @RequestBody ProductDTO dto){ return ResponseEntity.ok(productService.updateProduct(id, dto)); }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id){ productService.deleteProduct(id); return ResponseEntity.ok("deleted"); }
}
