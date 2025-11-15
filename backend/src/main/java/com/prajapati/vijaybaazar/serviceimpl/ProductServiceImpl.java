
package com.prajapati.vijaybaazar.serviceimpl;

import com.prajapati.vijaybaazar.service.ProductService;
import com.prajapati.vijaybaazar.dto.ProductDTO;
import com.prajapati.vijaybaazar.entity.Product;
import com.prajapati.vijaybaazar.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    private ProductDTO toDto(Product p){ return ProductDTO.builder().id(p.getId()).name(p.getName()).description(p.getDescription()).price(p.getPrice()).stockQuantity(p.getStockQuantity()).category(p.getCategory()).imageUrl(p.getImageUrl()).build(); }
    private Product toEntity(ProductDTO d){ return Product.builder().id(d.getId()).name(d.getName()).description(d.getDescription()).price(d.getPrice()).stockQuantity(d.getStockQuantity()).category(d.getCategory()).imageUrl(d.getImageUrl()).build(); }

    @Override public ProductDTO addProduct(ProductDTO dto){ return toDto(productRepository.save(toEntity(dto))); }
    @Override public List<ProductDTO> getAllProducts(){ return productRepository.findAll().stream().map(this::toDto).collect(Collectors.toList()); }
    @Override public ProductDTO getProductById(Long id){ return productRepository.findById(id).map(this::toDto).orElseThrow(() -> new RuntimeException("Not found")); }
    @Override public ProductDTO updateProduct(Long id, ProductDTO dto){ Product e = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found")); e.setName(dto.getName()); e.setDescription(dto.getDescription()); e.setPrice(dto.getPrice()); e.setStockQuantity(dto.getStockQuantity()); e.setCategory(dto.getCategory()); e.setImageUrl(dto.getImageUrl()); return toDto(productRepository.save(e)); }
    @Override public void deleteProduct(Long id){ productRepository.deleteById(id); }
}
