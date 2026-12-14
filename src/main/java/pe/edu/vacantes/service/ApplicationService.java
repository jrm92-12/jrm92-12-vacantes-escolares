package pe.edu.vacantes.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.vacantes.model.AcademicOffer;
import pe.edu.vacantes.model.ApplicationEvent;
import pe.edu.vacantes.model.ApplicationStatus;
import pe.edu.vacantes.model.EducationLevel;
import pe.edu.vacantes.model.Grade;
import pe.edu.vacantes.model.Role;
import pe.edu.vacantes.model.SchoolApplication;
import pe.edu.vacantes.model.UserAccount;
import pe.edu.vacantes.exception.ApplicationNotFoundException;
import pe.edu.vacantes.exception.DuplicateApplicationException;
import pe.edu.vacantes.exception.InvalidApplicationStateException;
import pe.edu.vacantes.exception.InvalidApplicationStateException.Reason;
import pe.edu.vacantes.exception.NoVacanciesException;
import pe.edu.vacantes.dto.ApplicationForm;
import pe.edu.vacantes.dto.ReviewForm;
import pe.edu.vacantes.repository.AcademicOfferRepository;
import pe.edu.vacantes.repository.ApplicationEventRepository;
import pe.edu.vacantes.repository.SchoolApplicationRepository;
import pe.edu.vacantes.repository.UserAccountRepository;
import pe.edu.vacantes.repository.ApplicationAttachmentRepository;
import pe.edu.vacantes.repository.ApplicationQuoteRepository;
import pe.edu.vacantes.model.ApplicationQuote;
import pe.edu.vacantes.model.QuoteStatus;
import pe.edu.vacantes.dto.QuoteForm;
import pe.edu.vacantes.model.ApplicationAttachment;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * Business rules live here as well as in the forms: ownership and workflow must
 * hold even when a caller bypasses a page or tampers with its hidden inputs.
 */
@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private static final int SCHOOL_YEAR = 2027;
    private static final Set<ApplicationStatus> ACTIVE = EnumSet.of(
            ApplicationStatus.ENVIADA, ApplicationStatus.EN_REVISION,
            ApplicationStatus.OBSERVADA, ApplicationStatus.APROBADA);
    private static final Set<ApplicationStatus> REVIEW_TARGETS = EnumSet.of(
            ApplicationStatus.EN_REVISION, ApplicationStatus.OBSERVADA,
            ApplicationStatus.APROBADA, ApplicationStatus.RECHAZADA);

    private final SchoolApplicationRepository applications;
    private final UserAccountRepository users;
    private final AcademicOfferRepository offers;
    private final ApplicationEventRepository events;
    private final AuditService audit;
    private final ApplicationAttachmentRepository attachments;
    private final ApplicationQuoteRepository quotes;

    @PersistenceContext
    private EntityManager entityManager;

    public ApplicationService(SchoolApplicationRepository applications,
                              UserAccountRepository users,
                              AcademicOfferRepository offers,
                              ApplicationEventRepository events,
                              AuditService audit, ApplicationAttachmentRepository attachments, ApplicationQuoteRepository quotes) {
        this.applications = applications;
        this.users = users;
        this.offers = offers;
        this.events = events;
        this.audit = audit;
        this.attachments = attachments;
        this.quotes = quotes;
    }

    public List<SchoolApplication> listForGuardian(String email) {
        requireGuardian(email);
        return applications.findByGuardianEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .stream().map(this::forView).toList();
    }

    public SchoolApplication getForGuardian(String id, String email) {
        requireGuardian(email);
        return forView(applications.findByIdAndGuardianEmailIgnoreCase(id, email)
                .orElseThrow(this::notFound));
    }

    public List<SchoolApplication> listForStaff(String query, String status) {
        String search = clean(query);
        if (search != null && search.length() > 80) {
            throw new IllegalArgumentException("La búsqueda admite hasta 80 caracteres.");
        }
        ApplicationStatus selected = null;
        String statusValue = clean(status);
        if (statusValue != null) {
            try {
                selected = ApplicationStatus.valueOf(statusValue);
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Selecciona un estado válido.");
            }
        }
        final ApplicationStatus filter = selected;
        final String needle = search == null ? null : search.toLowerCase(Locale.ROOT);
        return applications.findAllByOrderByCreatedAtDesc().stream()
                .filter(application -> filter == null || application.getStatus() == filter)
                .filter(application -> needle == null || matches(application, needle))
                .map(this::forView)
                .toList();
    }

    public SchoolApplication getForStaff(String id) {
        return forView(applications.findById(id).orElseThrow(this::notFound));
    }

    public List<ApplicationAttachment> attachments(String id, String email, boolean staff) {
        if (staff) getForStaff(id); else getForGuardian(id, email);
        return attachments.findByApplicationIdOrderByCreatedAtDesc(id);
    }

    @Transactional
    public void addAttachment(String id, MultipartFile file, String documentType, String email) {
        SchoolApplication application = getForGuardian(id, email);
        if (!application.isEditable()) throw new IllegalArgumentException("La solicitud ya no permite adjuntar documentos.");
        if (file == null || file.isEmpty() || file.getSize() > 5_242_880) throw new IllegalArgumentException("El archivo es obligatorio y no debe superar 5 MB.");
        String type = clean(documentType);
        if (type == null || !Set.of("Constancia de estudios","Copia de DNI","Libreta o ficha de progreso","Otro documento").contains(type)) throw new IllegalArgumentException("Selecciona un tipo de documento válido.");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!Set.of("application/pdf","image/jpeg","image/png").contains(contentType)) throw new IllegalArgumentException("Solo se permiten archivos PDF, JPG o PNG.");
        try {
            ApplicationAttachment attachment = new ApplicationAttachment(); attachment.setApplication(application); attachment.setDocumentType(type);
            attachment.setFileName(file.getOriginalFilename() == null ? "documento" : file.getOriginalFilename().replaceAll("[^A-Za-z0-9._-]", "_"));
            attachment.setContentType(contentType); attachment.setContent(file.getBytes()); attachment.setSize(file.getSize());
            attachments.save(attachment); audit.recordAfterCommit(email,"DOCUMENTO_ADJUNTADO",id,"Se adjuntó un documento a la solicitud.");
        } catch (IOException ex) { throw new IllegalArgumentException("No se pudo leer el archivo enviado."); }
    }

    public ApplicationAttachment attachmentForView(String applicationId, String attachmentId, String email, boolean staff) {
        attachments(applicationId,email,staff);
        return attachments.findByIdAndApplicationId(attachmentId,applicationId).orElseThrow(this::notFound);
    }

    public ApplicationQuote quoteForView(String id, String email, boolean staff) {
        if (staff) getForStaff(id); else getForGuardian(id,email);
        return quotes.findByApplicationId(id).orElse(null);
    }

    @Transactional
    public void saveQuote(String id, QuoteForm form, String staffEmail) {
        requireStaff(staffEmail); SchoolApplication application=getForStaff(id);
        if (application.getStatus()!=ApplicationStatus.APROBADA) throw new IllegalArgumentException("Primero debes aprobar el cupo antes de enviar una cotización.");
        if (form.getAcceptanceDeadline().isBefore(LocalDate.now(ZoneId.of("America/Lima")))) throw new IllegalArgumentException("La fecha límite debe ser futura.");
        ApplicationQuote quote=quotes.findByApplicationId(id).orElseGet(ApplicationQuote::new); quote.setApplication(application);
        quote.setEnrollmentAmount(form.getEnrollmentAmount()); quote.setMonthlyAmount(form.getMonthlyAmount()); quote.setMonthlyInstallments(form.getMonthlyInstallments()); quote.setAdditionalAmount(form.getAdditionalAmount()); quote.setNotes(clean(form.getNotes())); quote.setAcceptanceDeadline(form.getAcceptanceDeadline()); quote.setStatus(QuoteStatus.ENVIADA); quote.setUpdatedAt(Instant.now()); quotes.save(quote);
        audit.recordAfterCommit(staffEmail,"COTIZACION_ENVIADA",id,"Valores enviados: matrícula=" + form.getEnrollmentAmount() + ", mensualidad=" + form.getMonthlyAmount() + ", cuotas=" + form.getMonthlyInstallments() + ", adicionales=" + form.getAdditionalAmount() + ".");
    }

    @Transactional
    public void respondQuote(String id, boolean accept, String guardianEmail) {
        SchoolApplication application=getForGuardian(id,guardianEmail); ApplicationQuote quote=quotes.findByApplicationId(id).orElseThrow(this::notFound);
        if (quote.getStatus()!=QuoteStatus.ENVIADA) throw new IllegalArgumentException("La cotización ya fue respondida.");
        if (quote.getAcceptanceDeadline().isBefore(LocalDate.now(ZoneId.of("America/Lima")))) throw new IllegalArgumentException("La fecha límite de la cotización ya venció.");
        quote.setStatus(accept?QuoteStatus.ACEPTADA:QuoteStatus.RECHAZADA); quote.setUpdatedAt(Instant.now()); quotes.save(quote); audit.recordAfterCommit(guardianEmail,accept?"COTIZACION_ACEPTADA":"COTIZACION_RECHAZADA",id,"El apoderado respondió la propuesta económica.");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SchoolApplication create(ApplicationForm form, String email) {
        audit.record(email, "SOLICITUD_INTENTO_CREAR", null, "Inicio del envío de solicitud.");
        UserAccount guardian = requireGuardian(email);
        // Serialize this guardian's submissions so two simultaneous requests
        // cannot create duplicate active applications for the same student.
        entityManager.lock(guardian, LockModeType.PESSIMISTIC_WRITE);
        AcademicOffer offer = requireOffer(form.getOfferId());
        validateEducationLevel(form, offer);
        validateStudent(form, offer);
        ensureNoDuplicate(guardian, form.getStudentDocument().trim(), offer);

        Instant now = Instant.now();
        SchoolApplication application = new SchoolApplication();
        application.setId(UUID.randomUUID().toString());
        application.setReference("VAC-" + SCHOOL_YEAR + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        application.setGuardian(guardian);
        application.setOffer(offer);
        copyStudent(form, application);
        application.setStatus(ApplicationStatus.ENVIADA);
        application.setCreatedAt(now);
        application.setUpdatedAt(now);
        application = applications.saveAndFlush(application);
        addEvent(application, guardian, null, ApplicationStatus.ENVIADA,
                "El apoderado envió la solicitud de vacante.");
        events.flush();
        audit.recordAfterCommit(guardian.getEmail(), "SOLICITUD_CREADA", application.getId(),
                application.getReference() + ": solicitud enviada.");
        return forView(application);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SchoolApplication update(String id, ApplicationForm form, String email) {
        audit.record(email, "SOLICITUD_INTENTO_EDITAR", id, "Inicio de actualización de solicitud.");
        SchoolApplication application = getForGuardian(id, email);
        UserAccount guardian = application.getGuardian();
        entityManager.lock(guardian, LockModeType.PESSIMISTIC_WRITE);
        requireVersion(application, form.getVersion());
        if (!application.isEditable()) {
            throw new InvalidApplicationStateException(Reason.NOT_EDITABLE);
        }
        AcademicOffer offer = requireOffer(form.getOfferId());
        validateEducationLevel(form, offer);
        validateStudent(form, offer);
        String document = form.getStudentDocument().trim();
        if (!document.equals(application.getStudentDocument())
                || offer.getSchoolYear() != application.getOffer().getSchoolYear()) {
            ensureNoDuplicate(guardian, document, offer);
        }

        ApplicationStatus previous = application.getStatus();
        application.setOffer(offer);
        copyStudent(form, application);
        application.setStatus(ApplicationStatus.ENVIADA);
        application.setReviewNote(null);
        application.setUpdatedAt(Instant.now());
        application = applications.saveAndFlush(application);
        addEvent(application, guardian, previous, ApplicationStatus.ENVIADA,
                previous == ApplicationStatus.OBSERVADA
                        ? "El apoderado subsanó las observaciones y reenvió la solicitud."
                        : "El apoderado actualizó los datos de la solicitud.");
        events.flush();
        audit.recordAfterCommit(guardian.getEmail(), "SOLICITUD_ACTUALIZADA", application.getId(),
                application.getReference() + ": datos actualizados y solicitud enviada.");
        return forView(application);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void withdraw(String id, Long version, String email) {
        audit.record(email, "SOLICITUD_INTENTO_RETIRAR", id, "Inicio del retiro de solicitud.");
        SchoolApplication application = getForGuardian(id, email);
        entityManager.lock(application.getGuardian(), LockModeType.PESSIMISTIC_WRITE);
        requireVersion(application, version);
        if (!application.isWithdrawable()) {
            throw new InvalidApplicationStateException(Reason.NOT_WITHDRAWABLE);
        }
        ApplicationStatus previous = application.getStatus();
        application.setStatus(ApplicationStatus.RETIRADA);
        application.setUpdatedAt(Instant.now());
        applications.saveAndFlush(application);
        addEvent(application, application.getGuardian(), previous, ApplicationStatus.RETIRADA,
                "El apoderado retiró la solicitud.");
        events.flush();
        audit.recordAfterCommit(email, "SOLICITUD_RETIRADA", application.getId(),
                application.getReference() + ": retirada por el apoderado.");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void review(String id, ReviewForm form, String staffEmail) {
        audit.record(staffEmail, "SOLICITUD_INTENTO_REVISAR", id, "Inicio de revisión de solicitud.");
        UserAccount reviewer = requireStaff(staffEmail);
        SchoolApplication application = getForStaff(id);
        requireVersion(application, form.getVersion());
        if (!application.isWithdrawable()) {
            throw new InvalidApplicationStateException(Reason.NOT_REVIEWABLE);
        }
        ApplicationStatus next = form.getStatus();
        if (next == null || !REVIEW_TARGETS.contains(next)) {
            throw new IllegalArgumentException("Selecciona un estado de revisión válido.");
        }
        String note = clean(form.getNote());
        if (note != null && note.length() > 1200) {
            throw new IllegalArgumentException("La observación admite hasta 1200 caracteres.");
        }
        if ((next == ApplicationStatus.OBSERVADA || next == ApplicationStatus.RECHAZADA)
                && note == null) {
            throw new IllegalArgumentException(
                    "Escribe una observación para explicar qué debe corregirse o el motivo del rechazo.");
        }
        if (next == ApplicationStatus.APROBADA) {
            // Lock the offer, rather than merely counting seats: this serializes
            // approvals for different applications competing for the last seat.
            AcademicOffer offer = offers.findLockedById(application.getOffer().getId())
                    .orElseThrow(this::notFound);
            if (!offer.isActive() || offer.getSchoolYear() != SCHOOL_YEAR) {
                throw new IllegalArgumentException("La oferta seleccionada ya no está disponible.");
            }
            if (applications.countByOfferIdAndStatus(offer.getId(), ApplicationStatus.APROBADA)
                    >= offer.getCapacity()) {
                throw new NoVacanciesException();
            }
        }

        ApplicationStatus previous = application.getStatus();
        if (previous == next && java.util.Objects.equals(note, application.getReviewNote())) {
            throw new IllegalArgumentException("No hay cambios de estado u observación para guardar.");
        }
        application.setStatus(next);
        application.setReviewNote(note);
        application.setUpdatedAt(Instant.now());
        applications.saveAndFlush(application);
        addEvent(application, reviewer, previous, next,
                note == null ? "Admisiones actualizó el estado a " + next.getLabel() + "." : note);
        events.flush();
        audit.recordAfterCommit(reviewer.getEmail(), "SOLICITUD_REVISADA", application.getId(),
                application.getReference() + ": " + previous.name() + " → " + next.name() + ".");
    }

    /** Callers must authorize access to the application before requesting history. */
    public List<ApplicationEvent> history(String id) {
        return events.findByApplicationIdOrderByCreatedAtAsc(id).stream().peek(event -> {
            if (event.getActor() != null) {
                event.getActor().getFullName();
            }
        }).toList();
    }

    private UserAccount requireGuardian(String email) {
        UserAccount user = users.findByEmailIgnoreCase(email).orElseThrow(this::notFound);
        if (!user.isEnabled() || user.getRole() != Role.APODERADO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Esta operación está disponible para apoderados con una cuenta activa.");
        }
        return user;
    }

    private UserAccount requireStaff(String email) {
        UserAccount user = users.findByEmailIgnoreCase(email).orElseThrow(this::notFound);
        if (!user.isEnabled() || (user.getRole() != Role.ADMISION && user.getRole() != Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Necesitas una cuenta activa de admisiones.");
        }
        return user;
    }

    private AcademicOffer requireOffer(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Selecciona el grado al que deseas postular.");
        }
        AcademicOffer offer = offers.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona una oferta disponible."));
        LocalDateTime now = LocalDateTime.now(ZoneId.of("America/Lima"));
        if (!offer.isActive() || offer.getSchoolYear() != SCHOOL_YEAR
                || (offer.getAvailableFrom() != null && now.isBefore(offer.getAvailableFrom()))
                || (offer.getAvailableUntil() != null && now.isAfter(offer.getAvailableUntil()))) {
            throw new IllegalArgumentException("La oferta seleccionada ya no está disponible.");
        }
        return offer;
    }

    private void validateEducationLevel(ApplicationForm form, AcademicOffer offer) {
        EducationLevel selected = form.getEducationLevel();
        if (selected == null) {
            // Internal callers from older integrations may not yet send the
            // derived field; the web DTO rejects this before reaching here.
            selected = offer.getEducationLevel();
        }
        if (offer.getEducationLevel() != selected) {
            throw new IllegalArgumentException("La categoría no corresponde al grado seleccionado.");
        }
    }

    private void ensureNoDuplicate(UserAccount guardian, String document, AcademicOffer offer) {
        if (applications.existsByGuardianIdAndStudentDocumentHashAndOfferSchoolYearAndStatusIn(
                guardian.getId(), hashDocument(document), offer.getSchoolYear(), ACTIVE)) {
            throw new DuplicateApplicationException();
        }
    }

    private void validateStudent(ApplicationForm form, AcademicOffer offer) {
        requireText(form.getStudentFirstNames(), "los nombres del estudiante", 80);
        requireText(form.getStudentLastNames(), "los apellidos del estudiante", 100);
        if (form.getStudentDocument() == null
                || !form.getStudentDocument().trim().matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI del estudiante debe tener 8 dígitos.");
        }
        LocalDate birthDate = form.getBirthDate();
        if (birthDate == null
                || !birthDate.isBefore(LocalDate.now(ZoneId.of("America/Lima")))) {
            throw new IllegalArgumentException("Ingresa una fecha de nacimiento anterior a hoy.");
        }
        LocalDate cutoff = LocalDate.of(offer.getSchoolYear(), 3, 31);
        int age = Period.between(birthDate, cutoff).getYears();
        Integer normativeAge = normativeAge(offer.getGrade());
        if (normativeAge != null && (age < normativeAge || age > normativeAge + 2)) {
            throw new IllegalArgumentException("La edad no corresponde al grado para el " + cutoff
                    + ". Debe tener entre " + normativeAge + " y " + (normativeAge + 2)
                    + " años cumplidos al 31 de marzo del periodo.");
        }
        if (form.getGuardianMessage() != null && form.getGuardianMessage().length() > 1200) {
            throw new IllegalArgumentException("El mensaje admite hasta 1200 caracteres.");
        }
    }

    private Integer normativeAge(Grade grade) {
        if (grade == null || grade == Grade.PREUNIVERSITARIO) return null;
        String name = grade.name();
        if (name.equals("INICIAL_4")) return 4;
        if (name.equals("INICIAL_5")) return 5;
        if (name.startsWith("PRIMARIA_")) return Integer.parseInt(name.substring("PRIMARIA_".length())) + 5;
        if (name.startsWith("SECUNDARIA_")) return Integer.parseInt(name.substring("SECUNDARIA_".length())) + 11;
        return null;
    }

    private void requireText(String value, String label, int max) {
        if (value == null || value.isBlank() || value.trim().length() > max) {
            throw new IllegalArgumentException("Revisa " + label + " (máximo " + max + " caracteres).");
        }
    }

    private void requireVersion(SchoolApplication application, Long version) {
        if (version == null || version.longValue() != application.getVersion()) {
            throw new InvalidApplicationStateException(Reason.STALE_VERSION);
        }
    }

    private void copyStudent(ApplicationForm form, SchoolApplication application) {
        application.setStudentFirstNames(form.getStudentFirstNames().trim());
        application.setStudentLastNames(form.getStudentLastNames().trim());
        application.setStudentDocument(form.getStudentDocument().trim());
        application.setStudentDocumentHash(hashDocument(form.getStudentDocument().trim()));
        application.setBirthDate(form.getBirthDate());
        application.setGuardianMessage(clean(form.getGuardianMessage()));
    }

    private void addEvent(SchoolApplication application, UserAccount actor,
                          ApplicationStatus previous, ApplicationStatus next, String note) {
        ApplicationEvent event = new ApplicationEvent();
        event.setApplication(application);
        event.setActor(actor);
        event.setFromStatus(previous);
        event.setToStatus(next);
        event.setNote(note);
        event.setCreatedAt(Instant.now());
        events.save(event);
    }

    private boolean matches(SchoolApplication application, String needle) {
        return (application.getReference() + " " + application.getStudentFullName()
                + " " + application.getGuardian().getFullName()
                + " " + application.getGuardian().getEmail())
                .toLowerCase(Locale.ROOT).contains(needle);
    }

    private SchoolApplication forView(SchoolApplication application) {
        application.getOffer().getGrade();
        application.getGuardian().getFullName();
        return application;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String hashDocument(String value) {
        try { byte[] hash=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)); StringBuilder out=new StringBuilder(); for(byte b:hash) out.append(String.format("%02x",b)); return out.toString(); }
        catch (Exception e) { throw new IllegalStateException("No se pudo proteger el documento.",e); }
    }

    private ApplicationNotFoundException notFound() {
        // Use the same response for an unknown ID and another guardian's ID.
        return new ApplicationNotFoundException();
    }
}
