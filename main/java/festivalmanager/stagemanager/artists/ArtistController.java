package festivalmanager.stagemanager.artists;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import festivalmanager.festivals.Festival;
import org.springframework.web.bind.annotation.PostMapping;




@Controller
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class ArtistController {
    private final ArtistManager artistManager;

    ArtistController(@NotNull ArtistManager artistManager){
        this.artistManager=artistManager;
    }

    
    /** 
     * @param festival
     * @param model
     * @return String
     */
    @GetMapping("/festivals/{festival}/artists")
    public String showArtistList(@PathVariable Festival festival, Model model) {
        model.addAttribute("artists", artistManager.readAllArtist());
        model.addAttribute("festival", festival);
        model.addAttribute("newArtist", new Artist());

        return "artists/artists";
    }

    @GetMapping("/festivals/{festival}/artists/{artist}")
    public String showArtist(@PathVariable Festival festival, @PathVariable Artist artist, Model model) {
        model.addAttribute("artist", artist);
        model.addAttribute("festival", festival);

        return "artists/editartists";
    }
    

    @PostMapping("/festivals/{festival}/artists/{artist}/delete")
    public String deleteArtist(@PathVariable Festival festival, @PathVariable Artist artist, Model model) {
        try{
        artistManager.deleteArtist(artist);
        return "redirect:/festivals/{festival}/artists";
        } catch(Exception e) {
            model.addAttribute("artists", artistManager.readAllArtist());
            model.addAttribute("festival", festival);
            model.addAttribute("newArtist", new Artist());
            model.addAttribute("error", e);

            return "artists/artists";

        }
    }

    @PostMapping("/festivals/{festival}/artists/{artist}/edit")
    public String editArtist(@PathVariable Festival festival, 
        @PathVariable Artist artist, Model model, ArtistContents form) {
            
        form.editArtist(artistManager, artist);

        return "redirect:/festivals/{festival}/artists";
    }

    @PostMapping("/festivals/{festival}/artists/create")
    public String createArtist(@PathVariable Festival festival, ArtistContents form) {
        artistManager.createArtist(form.toArtist());
        
        return "redirect:/festivals/{festival}/artists";
    }
    
    

    public interface ArtistContents {

        String getName();
        Double getSalary();

        default Artist toArtist() {
            return new Artist(getName(), getSalary());
        }

        default void editArtist(ArtistManager artistManager, Artist artist) {
            artistManager.setArtistName(artist.getId(), getName());
            artistManager.setArtistSalary(artist.getId(), getSalary());
            return;
        }
    }
    
    
    
}
