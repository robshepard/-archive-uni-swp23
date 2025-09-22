package festivalmanager.authmanager;

import jakarta.validation.constraints.NotEmpty;

public class Register {
	private @NotEmpty String username, password;



	//Creates a Register object to help the account creation process
	public Register(String username, String password){
		this.username = username.toLowerCase();
		this.password = password;
	}

	
	/** 
	 * @return String
	 */
	public String getPassword() {
		return password;
	}

	public String getUsername() {
		return username;
	}
}
