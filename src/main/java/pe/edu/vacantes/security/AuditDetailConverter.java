package pe.edu.vacantes.security;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
@Converter
public class AuditDetailConverter implements AttributeConverter<String,String> {
 private final StudentDocumentConverter delegate=new StudentDocumentConverter();
 public String convertToDatabaseColumn(String value){ return delegate.convertToDatabaseColumn(value); }
 public String convertToEntityAttribute(String value){ return delegate.convertToEntityAttribute(value); }
}
