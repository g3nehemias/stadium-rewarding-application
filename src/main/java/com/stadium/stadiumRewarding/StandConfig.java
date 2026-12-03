package com.stadium.stadiumRewarding;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "stadium")
public class StandConfig {
	
	private List<Stand> stands;
	
	public List<Stand> getStand() {
		return stands;
	}
	
	public void setStands(List<Stand> stands) {
		this.stands = stands;
	}
	
	public static class Stand {
		private String name;
		private int availableSeats;
		private BigDecimal discountPrice;
		
		public String getName() {
			return name;
		}
		
		public void setName(String name) {
			this.name = name;
		}
		
		public int getAvailableSeats() {
			return availableSeats;
		}
		
		public void setAvailableSeats (int availableSeats) {
			this.availableSeats = availableSeats;
		}
		
		public BigDecimal getDiscountPrice() {
			return discountPrice;
		}
		
		public void setDiscountPrice (BigDecimal discountPrice) {
			this.discountPrice = discountPrice;
		}
		
		public BigDecimal getEstimatedEarnings() {
			return discountPrice.multiply(
					BigDecimal.valueOf(availableSeats)
				);
		}
		
	}
}
