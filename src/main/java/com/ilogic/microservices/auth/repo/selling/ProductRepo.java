package com.ilogic.microservices.auth.repo.selling;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.selling.Product;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {

}