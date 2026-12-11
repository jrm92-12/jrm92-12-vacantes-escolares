package pe.edu.vacantes.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.vacantes.model.ApplicationQuote;
public interface ApplicationQuoteRepository extends JpaRepository<ApplicationQuote,Long> { Optional<ApplicationQuote> findByApplicationId(String applicationId); }
