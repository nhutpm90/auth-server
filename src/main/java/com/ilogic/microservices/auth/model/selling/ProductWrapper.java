package com.ilogic.microservices.auth.model.selling;

import java.util.List;

public class ProductWrapper {

	private Long id;
	private String name;
	private Long price;

	private Long discountedPrice;
	private String discount;
	private String description;

	private List<String> images;

//	private List<String> hubs;

	private Long boxSellingId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getPrice() {
		return price;
	}

	public void setPrice(Long price) {
		this.price = price;
	}

	public List<String> getImages() {
		return images;
	}

	public void setImages(List<String> images) {
		this.images = images;
	}

	public Long getDiscountedPrice() {
		return discountedPrice;
	}

	public void setDiscountedPrice(Long discountedPrice) {
		this.discountedPrice = discountedPrice;
	}

	public String getDiscount() {
		return discount;
	}

	public void setDiscount(String discount) {
		this.discount = discount;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getBoxSellingId() {
		return boxSellingId;
	}

	public void setBoxSellingId(Long boxSellingId) {
		this.boxSellingId = boxSellingId;
	}

}