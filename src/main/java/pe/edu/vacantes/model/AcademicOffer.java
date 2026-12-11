package pe.edu.vacantes.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="academic_offers",uniqueConstraints=@UniqueConstraint(columnNames={"grade","school_year","campus","section_label"}))
@Getter @Setter @NoArgsConstructor
public class AcademicOffer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR) @Enumerated(EnumType.STRING) @Column(nullable=false,length=25) private Grade grade;
    @Enumerated(EnumType.STRING) @Column(name="education_level",nullable=false,length=25) private EducationLevel educationLevel;
    @Column(name="school_year",nullable=false) private int schoolYear=2027;
    @Column(nullable=false,length=100) private String campus="Sede de referencia";
    @Column(name="section_label",nullable=false,length=80) private String sectionLabel="General";
    @Column(nullable=false) private int capacity=25;
    @Column(nullable=false) private boolean active=true;
    @Column(name="available_from") private LocalDateTime availableFrom;
    @Column(name="available_until") private LocalDateTime availableUntil;

    @PrePersist @PreUpdate
    private void assignEducationLevel() {
        if (educationLevel == null && grade != null) {
            educationLevel = EducationLevel.valueOf(grade.getLevel().toUpperCase());
        }
        if (sectionLabel == null || sectionLabel.isBlank()) sectionLabel = "General";
    }

    public String getDisplayGrade() { return grade == Grade.PREUNIVERSITARIO ? sectionLabel : grade.getLabel(); }
}
