package festivalmanager.festivalimage;

import org.springframework.stereotype.Service;

import festivalmanager.festivals.Festival;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.IOException;
import java.io.WriteAbortedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Service
public class FestivalImageManager {
    private final FestivalImageRepository festivalImageRepository;

    public FestivalImageManager(@NotNull FestivalImageRepository festivalImageRepository) {
        this.festivalImageRepository = festivalImageRepository;
    }

    
    /** 
     * @param createFestivalImage(
     * @return FestivalImage
     */
    public FestivalImage createFestivalImage(Festival festival, @NotBlank String imageName,
											 @NotBlank String displayName){
        return festivalImageRepository.save(new FestivalImage(festival, imageName, displayName));
    }
    
    public FestivalImage createFestivalImage(FestivalImage festivalImage){
        return festivalImageRepository.save(festivalImage);
    }

    public Optional<FestivalImage> findByFestival(Festival festival){
        return festivalImageRepository.findByFestival(festival);
    }

    /**
     *
     * @param festival
     * @param imageName
     * @param displayName
     * 
     * saving new image and deleting old existing image
     */
    public void overwriteImage(Festival festival, @NotBlank String imageName, @NotBlank String displayName) {

        Path path = Paths.get(findByFestival(festival).get().getImageName());

		FestivalImage festivalImage = findByFestival(festival).get();
        festivalImage.setImageName(imageName);
        festivalImage.setDisplayName(displayName);
		festivalImageRepository.save(festivalImage);

       try {
                Files.deleteIfExists(path);
            } catch (IOException err) {
                err.printStackTrace();
            }
             
    }

    public void setDisplayName(FestivalImage festivalImage, @NotBlank String displayName) {
        festivalImage.setDisplayName(displayName);
    }

    /**
     * @throws WriteAbortedException
     * 
     * creating a directory for images 
     */

    public void init() throws WriteAbortedException {
        try {
        Files.createDirectories(Paths.get("./upload"));
        } catch (IOException e) {
        	throw new WriteAbortedException("Could not initialize folder for upload!", e);
        }
    }

    public void deleteByFestival(Festival festival){
        Path path = Paths.get(findByFestival(festival).get().getImageName());
        festivalImageRepository.deleteById(
            festivalImageRepository.findByFestival(festival).get().getId());
            
         try {
                Files.deleteIfExists(path);
            } catch (IOException err) {
                err.printStackTrace();
            }
    }

}