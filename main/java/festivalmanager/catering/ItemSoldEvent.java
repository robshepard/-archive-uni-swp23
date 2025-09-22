package festivalmanager.catering;

public class ItemSoldEvent {
	private final String productName;
	private final int quantitySold;
	private final Long festivalId;

	public ItemSoldEvent(ConsumableKey consumableKey, int quantitySold, Long festivalId) {
		this.productName = consumableKey.getName(); // Extracting product name from ConsumableKey
		this.quantitySold = quantitySold;
		this.festivalId = festivalId;
	}

	
	/** 
	 * @return String
	 */
	public String getProductName() {
		return productName;
	}

	public int getQuantitySold() {
		return quantitySold;
	}

	public Long getFestivalId() {
		return festivalId;
	}
}
