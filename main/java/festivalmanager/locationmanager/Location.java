package festivalmanager.locationmanager;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Represents physical Locations in code, e.g. stages.
 * <br><br>Location business logic is primarily handled in {@link LocationManager}.
 * @author Magnus Bergmann
 */
@Entity
public class Location {

	private @Id @GeneratedValue Long id;
	private @NotEmpty @NotNull String name;
	private @NotEmpty @NotNull String address;
	private @NotEmpty @NotNull String contact;

	public Location(){}

	public Location(String name, String address, String contact){
		this.name = name;
		this.address = address;
		this.contact = contact;
	}

	
	/** 
	 * @return String
	 */
	public String getName() {
		return name;
	}

	public String getAddress() {
		return address;
	}

	public String getContact() {
		return contact;
	}

	public Long getId() {
		return id;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}
}
