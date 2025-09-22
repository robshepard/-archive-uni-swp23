package festivalmanager.feslocation;

import festivalmanager.festivals.Festival;
import festivalmanager.locationmanager.Location;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Feslocation {
    
    @OneToOne
    private Festival festival;
    @ManyToOne
    private Location location;
    private @Id @GeneratedValue Long id;

    public Feslocation(){}

    public Feslocation(Festival festival, Location location) {
        this.festival = festival;
        this.location = location;
    }

    
    /** 
     * @return Festival
     */
    public Festival getFestival() {
        return festival;
    }

    public Location getLocation() {
        return location;
    }
    
    public Long getId() {
        return id;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

}