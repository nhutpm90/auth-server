package com.ilogic.microservices.auth.model.selling;

import java.util.List;

public class ProductsWrapper {

	private List<ProductWrapper> products;

	public List<ProductWrapper> getProducts() {
		return products;
	}

	public void setProducts(List<ProductWrapper> products) {
		this.products = products;
	}

}