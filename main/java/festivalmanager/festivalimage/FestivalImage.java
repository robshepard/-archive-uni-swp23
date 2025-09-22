package festivalmanager.festivalimage;

import festivalmanager.festivals.Festival;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import jakarta.persistence.OneToOne;

@Entity
public class FestivalImage {
    
    @Id
    @GeneratedValue
    private Long id;
    private String imageName;
    @OneToOne
    private Festival festival;
    private String displayName;

 

    public FestivalImage(){}

    public FestivalImage(Festival festival, String imageName, String displayName){
        this.festival=festival;
        this.imageName=imageName;
        this.displayName=displayName;
    }
  
    
    /** 
     * @return Long
     */
    public Long getId() {
        return id;
    }
    public String getImageName() {
        return imageName;
    }

      public Festival getFestival() {
        return festival;
    }
    
    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
