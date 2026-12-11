package pe.edu.vacantes.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="application_attachments")
@Getter @Setter @NoArgsConstructor
public class ApplicationAttachment {
    @Id @Column(length=36) private String id = UUID.randomUUID().toString();
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="application_id", nullable=false) private SchoolApplication application;
    @Column(name="document_type",nullable=false,length=50) private String documentType;
    @Column(name="file_name",nullable=false,length=180) private String fileName;
    @Column(name="content_type",nullable=false,length=100) private String contentType;
    @Lob @Basic(fetch=FetchType.LAZY) @Column(nullable=false,columnDefinition="LONGBLOB") private byte[] content;
    @Column(nullable=false) private long size;
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
}
