package festivalmanager.festivalimage;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import festivalmanager.festivals.Festival;

public interface FestivalImageRepository extends CrudRepository<FestivalImage, Long> {
    
    @Override
    Streamable<FestivalImage> findAll();
    Optional<FestivalImage> findByFestival(Festival festival);
}
