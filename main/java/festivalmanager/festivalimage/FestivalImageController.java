package festivalmanager.festivalimage;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.ui.Model;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.Resource;

import festivalmanager.festivals.Festival;
import jakarta.validation.constraints.NotNull;

@Controller
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class FestivalImageController {

    private FestivalImageManager festivalImageManager;

    FestivalImageController(@NotNull FestivalImageManager festivalImageManager){
        this.festivalImageManager=festivalImageManager;
    }

    
    /** 
     * @param festival
     * @param model
     * @return String
     */
    @GetMapping("/festival/{festival}/image")
    public String showUploadForm(@PathVariable Festival festival, Model model) {
        model.addAttribute("festivalImage", festivalImageManager.findByFestival(festival));
        model.addAttribute("imageEntity", new FestivalImage());
        return "festivalimage";
    }

    @PostMapping("/festival/{festival}/upload")
    public String handleFileUpload(@PathVariable Festival festival, @RequestParam("file") MultipartFile file,
								   @ModelAttribute FestivalImage imageEntity) {
        try {
            byte[] bytes = file.getBytes();
            Path path = Paths.get("./upload/" + festival.getId() + "-" + file.getOriginalFilename());
            String displayName = (festival.getId() + "-" + file.getOriginalFilename());

            // new idea: load function in manager, generates url for image, then returns url as string
           
            if(festivalImageManager.findByFestival(festival).isPresent()){
                festivalImageManager.overwriteImage(festival, path.toString(), displayName);
            } else {
                festivalImageManager.createFestivalImage(festival, path.toString(), displayName);
            }

            Files.write(path, bytes);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return "redirect:/festival/{festival}/image";
	}

     @PostMapping("/festival/{festival}/delete")
    public String deleteImage(@PathVariable Festival festival){
        festivalImageManager.deleteByFestival(festival);
        return "redirect:/festival/{festival}/image";
    }

    @GetMapping("/images/{festivalImage}")
	@PreAuthorize("permitAll()")
	@ResponseBody
    public ResponseEntity<Resource> serveImage(@PathVariable FestivalImage festivalImage) {
        try {
           
            Path imagePath = Paths.get(festivalImage.getImageName());
            Resource resource = new UrlResource(imagePath.toUri());

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(resource);

        } catch (MalformedURLException e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }
}
