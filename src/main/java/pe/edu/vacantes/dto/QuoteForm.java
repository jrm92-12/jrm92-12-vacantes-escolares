package pe.edu.vacantes.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Getter @Setter
public class QuoteForm {
 @NotNull @DecimalMin(value="0.00") private BigDecimal enrollmentAmount;
 @NotNull @DecimalMin(value="0.00") private BigDecimal monthlyAmount;
 @Min(1) @Max(24) private int monthlyInstallments=10;
 @NotNull @DecimalMin(value="0.00") private BigDecimal additionalAmount=BigDecimal.ZERO;
 @Size(max=1200) private String notes;
 @NotNull private LocalDate acceptanceDeadline;
}
