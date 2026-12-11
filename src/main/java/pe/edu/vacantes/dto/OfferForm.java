package pe.edu.vacantes.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import pe.edu.vacantes.model.EducationLevel;
@Getter @Setter
public class OfferForm {
    @NotNull(message="Selecciona una categoría educativa.") private EducationLevel educationLevel;
    @NotBlank(message="Escribe el grado o curso.") @Size(max=80) private String gradeLabel;
    @NotBlank(message="Escribe la sección o grupo.") @Size(max=80) private String sectionLabel;
    @NotBlank(message="Escribe la sede.") @Size(max=100) private String campus="Sede de referencia";
    @Min(value=2027,message="El periodo mínimo es 2027.") @Max(value=2100,message="El periodo no es válido.") private int schoolYear=2027;
    @Min(value=0,message="El cupo no puede ser negativo.") @Max(value=10000,message="El cupo no puede superar 10000.") private int capacity=25;
}
