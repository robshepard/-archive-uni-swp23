package festivalmanager.catering;

import java.io.Serializable;
import java.util.Objects;

public class ConsumableKey implements Serializable {
	private String name;
	private Long festivalId;

	public ConsumableKey() {}

	public ConsumableKey(String name, Long festivalId) {
		this.name = name;
		this.festivalId = festivalId;
	}
	
	/** 
	 * @param o
	 * @return boolean
	 * merges the name and festivalId into one key for maps, to deferientate in case festivals
	   posseses items with the same name
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ConsumableKey that = (ConsumableKey) o;
		return name.equalsIgnoreCase(that.name) && Objects.equals(festivalId, that.festivalId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(name.toLowerCase(), festivalId);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}


	public Long getFestivalId() {
		return festivalId;
	}

	public void setFestivalId(Long festivalId) {
		this.festivalId = festivalId;
	}
}
