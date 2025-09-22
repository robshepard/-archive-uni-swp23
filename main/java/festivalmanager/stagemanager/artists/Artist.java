package festivalmanager.stagemanager.artists;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;

//Artist is the representation of an Artist AND their private support staff. Artists are assigned to Events.

@Entity
public class Artist {
	private @Id @GeneratedValue Long id;
    @NotEmpty
    private String name;
    @PositiveOrZero
    private Double salary;

    public Artist(){};

    public Artist(String name, Double salary){
        this.name = name;
        this.salary = salary;
    }

    
    /** 
     * @return String
     */
    public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

    public Double getSalary() {
		return salary;
	}

	public void setSalary(Double salary) {
		this.salary = salary;
	}

  public Long getId(){
    return id;
  }
}