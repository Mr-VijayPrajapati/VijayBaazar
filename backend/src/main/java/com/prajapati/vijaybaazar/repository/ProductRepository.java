
package com.prajapati.vijaybaazar.repository;

import com.prajapati.vijaybaazar.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {}
