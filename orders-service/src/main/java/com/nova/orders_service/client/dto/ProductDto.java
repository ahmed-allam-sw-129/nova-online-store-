package com.nova.orders_service.client.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDto {

	private Integer productId;

	@JsonAlias({"name", "productName"})
	private String productName;

	private BigDecimal price;

	@JsonAlias({"stockQuantity", "stock"})
	private Integer stock;

	private Boolean isActive;

	public ProductDto(Integer productId, String productName, BigDecimal price, Integer stock) {
		this.productId = productId;
		this.productName = productName;
		this.price = price;
		this.stock = stock;
	}
}
