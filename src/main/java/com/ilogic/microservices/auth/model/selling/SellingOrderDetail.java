package com.ilogic.microservices.auth.model.selling;

import java.util.List;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class SellingOrderDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Long productId;

	private String productName;

	private Long productPrice;

	private Long productDiscountedPrice;

	private String productDiscount;

	private String productDescription;

	@ElementCollection(targetClass=String.class)
	private List<String> productImages;

	private Long categoryId;

	@ManyToOne
	@JoinColumn(name = "selling_order_id", nullable = false)
	@JsonIgnore
	private SellingOrder sellingOrder;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Long getProductPrice() {
		return productPrice;
	}

	public void setProductPrice(Long productPrice) {
		this.productPrice = productPrice;
	}

	public SellingOrder getSellingOrder() {
		return sellingOrder;
	}

	public void setSellingOrder(SellingOrder sellingOrder) {
		this.sellingOrder = sellingOrder;
	}

	public Long getProductDiscountedPrice() {
		return productDiscountedPrice;
	}

	public void setProductDiscountedPrice(Long productDiscountedPrice) {
		this.productDiscountedPrice = productDiscountedPrice;
	}

	public String getProductDiscount() {
		return productDiscount;
	}

	public void setProductDiscount(String productDiscount) {
		this.productDiscount = productDiscount;
	}

	public String getProductDescription() {
		return productDescription;
	}

	public void setProductDescription(String productDescription) {
		this.productDescription = productDescription;
	}

	public List<String> getProductImages() {
		return productImages;
	}

	public void setProductImages(List<String> productImages) {
		this.productImages = productImages;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

}