package pe.edu.vacantes.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="application_quotes") @Getter @Setter @NoArgsConstructor
public class ApplicationQuote {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="application_id",unique=true,nullable=false) private SchoolApplication application;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal enrollmentAmount;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal monthlyAmount;
 @Column(nullable=false) private int monthlyInstallments;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal additionalAmount=BigDecimal.ZERO;
 @Column(length=1200) private String notes;
 @Column(nullable=false) private LocalDate acceptanceDeadline;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private QuoteStatus status=QuoteStatus.BORRADOR;
 @Column(nullable=false) private Instant updatedAt=Instant.now();
}
