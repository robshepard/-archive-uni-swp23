package festivalmanager.catering;

import jakarta.persistence.*;

@Entity
@IdClass(ConsumableKey.class)
public class Consumable {
	@Id
	private String name;

	@Id
	private Long festivalId;

	private float price;
	private String type;
	private int stock;
	private float buyingPrice;

	private Long id;
	private int minStock;
	protected Consumable(){}
	public Consumable(String name, float price, int stock, String type, float buyingPrice, int minStock, Long festivalId) {
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.type = type;
		this.buyingPrice = buyingPrice;
		this.festivalId = festivalId;
		this.minStock = minStock;
	}

	
	/** 
	 * @return String
	 */
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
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

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		if (price < 0) {
			throw new IllegalArgumentException("Price cannot be negative");
		}
		this.price = price;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		if (stock < 0) {
			throw new IllegalArgumentException("Stock cannot be negative");
		}
		this.stock = stock;
	}
	public float getBuyingPrice() {
		return buyingPrice;
	}

	public void setBuyingPrice(float buyingPrice) {
		if (buyingPrice < 0) {
			throw new IllegalArgumentException("Buying price cannot be negative");
		}
		this.buyingPrice = buyingPrice;
	}

	public Long getFestivalId() {
		return festivalId;
	}

	public void setFestivalId(Long festivalId) {
		this.festivalId = festivalId;
	}
	public int getMinStock() {
		return minStock;
	}

	public void setMinStock(int minStock) {
		if (minStock < 0) {
			throw new IllegalArgumentException("Minimum stock cannot be negative");
		}
		this.minStock = minStock;
	}
}
