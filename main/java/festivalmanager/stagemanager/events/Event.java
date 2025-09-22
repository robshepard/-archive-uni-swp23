package festivalmanager.stagemanager.events;

//Event is the base class for all timeslots that need something in them. They are the building blocks of lineups.

import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.artists.Artist;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a physical Show/Performance in code.
 * <br></br>Frontend should interact here via StageManager/Areas.
 * @author magnus
**/
@Entity
public class Event {

	private @Id @GeneratedValue Long id;
	//private @OneToOne Artist artist;
	@ManyToOne
	private Artist artist;
	private String name;
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	@ManyToOne
	private Area area;

	/**
	 * @param artist represents the intial Artist with will be performing
	 * @param name represents the initial Name of the Event
	 * @param startTime represent a UNIX timestamp when the Event will begin
	 * @param endTime represent a UNIX timestamp when the Event will end -> startTime < endTime
	 */
	public Event(Artist artist, @NotBlank @NotNull String name,
				 @NotNull LocalDateTime startTime, @NotNull LocalDateTime endTime, Area area){
		this.artist = artist;
		this.name = name;
		this.startTime = startTime;
		this.endTime = endTime;
		this.area = area;
	}

	public Event() {

	}

	/**
	 * returns the Artist which is/will be Performing
	 * @return returns the Artist as Artist
	 */
	public Artist getArtist() {
		return artist;
	}
	/**
	 * returns the Name of the Event
	 * @return returns the Name as String
	 */
	public String getName() {
		return name;
	}

	/**
	 * returns when the Event will start
	 * @return returns the StartingTime as Timestamp
	 */
	public LocalDateTime getStartTime() {
		return startTime;
	}

	
	/** 
	 * @return String
	 */
	public String getStartFormatted() {
		return startTime.format(DateTimeFormatter.ofPattern("dd.MM.yy, HH:mm"));
	}

	/**
	 * returns when the Event will end
	 * @return returns the EndTime as Timestamp
	 */
	public LocalDateTime getEndTime() {
		return endTime;
	}

	public String getEndFormatted() {
		return endTime.format(DateTimeFormatter.ofPattern("dd.MM.yy, HH:mm"));
	}

	public void setStartTime(LocalDateTime dateTime) {
		startTime = dateTime;
	}

	public void setEndTime(LocalDateTime dateTime) {
		endTime = dateTime;
	}

	/**
	 * Sets the Artist which performs/will be performing if it's existing
	 **/
	public void setArtist(Artist artist) {
		this.artist = artist;
	}

	/**
	 * Sets the Name of the Event if it's existing and the Name is not Blank
	 **/
	public void setName(@NotNull @NotBlank String name) {
		this.name = name;
	}

	/**
	 * Sets the Timestamp when event will commence if it's exists

	public void setStartTime(@NotNull LocalDateTime startTime) {
		Assert.isTrue(endTime.before(startTime),
			"The endTimeStamp should be afet the Start TimeStamp");
		this.startTime = startTime;
	}
	/**
	 * Sets the Timestamp when event will end if it's exists

	public void setEndTime(@NotNull Timestamp endTime) {
		Assert.isTrue(endTime.before(startTime),
			"The endTimeStamp should be afet the Start TimeStamp");
		this.endTime = endTime;
	}
	 **/

	public Long getId() {
		return id;
	}

	public Area getArea() {
		return area;
	}
}
