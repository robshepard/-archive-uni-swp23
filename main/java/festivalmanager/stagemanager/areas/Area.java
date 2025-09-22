package festivalmanager.stagemanager.areas;

import festivalmanager.festivals.Festival;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;


/**
 * Represents physical areas in code, e.g. stages. Can be locked or unlocked.
 * <br><br>Area business logic is primarily handled in {@link AreaManager}.
 * @author Eliah Lohr
 */
@Entity
public class Area {
	private String name;
	private Boolean islocked;
	private @Id @GeneratedValue Long id;

	//Areas have multiple events.
	//Cascade handles events if area gets deleted, updated,...
	@ManyToOne
	@Cascade({CascadeType.MERGE})
	private Festival festival;

	private String type;
	private Integer capacity;

	/**
	 * Empty constructor. Required by Springboot.
	 */
	public Area() { }

	/**
	 * Creates a new area object.
	 * Areas are default unlocked.
	 * @param name  The initial area name.
	 */
	public Area(@NotBlank String name, Festival festival, @NotBlank String type, Integer capacity) {
		this.name = name;
		this.islocked = false;
		this.festival = festival;
		this.type = type;
		if(capacity >= 0) {
			this.capacity = capacity;
		} else {
			this.capacity = 0;
		}
	}

	/**
	 * Returns the area name.
	 * @return Area name as String.
	 */
	public String getName() {
		return name;
	}

	
	/** 
	 * @return Long
	 */
	public Long getId() {
		return id;
	}

	public String getType(){
		return type;
	}

	public Festival getFestival() {
		return festival;
	}

	public void setType(String type) {
		if(!type.isBlank()) {
			this.type = type;
		}
	}

	/**
	 * Returns true if the area is locked.
	*/
	public Boolean isLocked() {
		return islocked;
	}

	/**
	 * Sets new area name.
	 */
	public void updateName(@NotBlank String name) {
		this.name = name;
	}

	public Integer getCapacity(){
		return capacity;
	}

	public String getCapacityFormatted() {
		return String.format("%,d", capacity);
	}

	public void setCapacity(Integer capacity) {
		if(capacity >=0) {
			this.capacity = capacity;
		}
	}

	/**
	 * Locks the area.
	 * @throws IllegalStateException If area is already locked.
	 */
	public void lock() {
		islocked = true;
	}

	/**
	 * Sets new area name if valid String is passed.
	 * @throws IllegalStateException If area is already unlocked.
	 */
	public void unlock() {
		islocked = false;
	}

	public Boolean getIslocked() {
		return islocked;
	}
}
