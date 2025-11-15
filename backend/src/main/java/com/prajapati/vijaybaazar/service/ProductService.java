
package com.prajapati.vijaybaazar.service;

import com.prajapati.vijaybaazar.dto.ProductDTO;
import java.util.List;

public interface ProductService {
    ProductDTO addProduct(ProductDTO dto);
    List<ProductDTO> getAllProducts();
    ProductDTO getProductById(Long id);
    ProductDTO updateProduct(Long id, ProductDTO dto);
    void deleteProduct(Long id);
}
