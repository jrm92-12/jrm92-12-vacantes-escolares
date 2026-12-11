package pe.edu.vacantes.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import pe.edu.vacantes.model.ApplicationAttachment;
public interface ApplicationAttachmentRepository extends JpaRepository<ApplicationAttachment,String> {
    List<ApplicationAttachment> findByApplicationIdOrderByCreatedAtDesc(String applicationId);
    Optional<ApplicationAttachment> findByIdAndApplicationId(String id,String applicationId);
}
