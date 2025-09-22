package festivalmanager.festivals;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import festivalmanager.locationmanager.Location;
import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import jakarta.persistence.ManyToOne;

@Entity
public class Festival {
    private String name;
    private LocalDateTime start;
    private LocalDateTime end;
    private @Id @GeneratedValue Long id;
    @ManyToOne
    private Location location;


    public Festival(){}

    public Festival(String name, LocalDateTime start, LocalDateTime end) {
            this.name = name;
            this.start = start;
            this.end = end;
    }

	
    /** 
     * @return String
     */
    public String getName() {
    return name;
    }

    public LocalDateTime getStart() {
        return start;
    }

	public String getStartFormatted() {
		return start.format(DateTimeFormatter.ofPattern("dd.MM.yy, HH:mm"));
	}

    public LocalDateTime getEnd() {
        return end;
    }

	public String getEndFormatted() {
		return end.format(DateTimeFormatter.ofPattern("dd.MM.yy, HH:mm"));
	}

	public Long getId() {
        return id;
    }

    public Location getLocation(){
        return location;
    }

    public void setLocation(Location location){
        this.location = location;
    }

    }
