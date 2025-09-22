package festivalmanager.locationmanager;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class LocationForm {
		private @NotEmpty @NotNull String name;
		private @NotEmpty @NotNull String address;
		private @NotEmpty @NotNull String contact;


		
		/** 
		 * @return Location
		 */
		public Location toLocation(){
			return new Location(this.name,this.address,this.contact);
		}

		public String getName() {
			return name;
		}

		public String getAddress() {
			return address;
		}

		public String getContact() {
			return contact;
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
