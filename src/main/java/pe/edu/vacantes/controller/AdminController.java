package pe.edu.vacantes.controller;

import java.security.Principal;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.vacantes.model.Role;
import pe.edu.vacantes.model.UserAccount;
import pe.edu.vacantes.model.AcademicOffer;
import pe.edu.vacantes.model.EducationLevel;
import pe.edu.vacantes.model.Grade;
import pe.edu.vacantes.dto.OfferForm;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import pe.edu.vacantes.repository.AcademicOfferRepository;
import java.time.LocalDateTime;
import pe.edu.vacantes.repository.AuditEventRepository;
import pe.edu.vacantes.repository.SchoolApplicationRepository;
import pe.edu.vacantes.model.ApplicationStatus;
import pe.edu.vacantes.repository.UserAccountRepository;
import pe.edu.vacantes.service.AuditService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserAccountRepository users;
    private final AuditEventRepository audits;
    private final AuditService audit;
    private final AcademicOfferRepository offers;
    private final SchoolApplicationRepository applications;

    public AdminController(UserAccountRepository users, AuditEventRepository audits, AuditService audit,
                           AcademicOfferRepository offers, SchoolApplicationRepository applications) {
        this.users = users; this.audits = audits; this.audit = audit; this.offers = offers; this.applications = applications;
    }

    @GetMapping("/vacantes")
    public String offers(@RequestParam(required = false) String level, Principal principal, Model model) {
        requireAdmin(principal);
        EducationLevel selected = null;
        if (level != null && !level.isBlank()) {
            try { selected = EducationLevel.valueOf(level); }
            catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría seleccionada no es válida.");
            }
        }
        final EducationLevel filter = selected;
        model.addAttribute("offers", offers.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .filter(offer -> filter == null || offer.getEducationLevel() == filter).toList());
        model.addAttribute("educationLevels", EducationLevel.values());
        model.addAttribute("grades", Grade.values());
        model.addAttribute("selectedLevel", selected == null ? "" : selected.name());
        model.addAttribute("offerForm", new OfferForm());
        model.addAttribute("pageTitle", "Gestión de vacantes");
        return "admin/offers";
    }

    @PostMapping("/vacantes/nueva")
    @Transactional
    public String createOffer(@Valid @ModelAttribute("offerForm") OfferForm form, BindingResult errors,
                              Principal principal, Model model, RedirectAttributes flash) {
        UserAccount actor = requireAdmin(principal);
        if (errors.hasErrors()) return offers(null, principal, model);
        Grade grade = gradeFrom(form.getEducationLevel(), form.getGradeLabel());
        if (grade == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El grado no corresponde a la categoría seleccionada.");
        AcademicOffer offer = new AcademicOffer(); offer.setGrade(grade);
        offer.setEducationLevel(form.getEducationLevel()); offer.setSectionLabel(form.getSectionLabel().trim());
        offer.setCampus(form.getCampus().trim()); offer.setSchoolYear(form.getSchoolYear()); offer.setCapacity(form.getCapacity());
        offers.saveAndFlush(offer);
        audit.recordAfterCommit(actor.getEmail(), "OFERTA_CREADA", offer.getId().toString(), "Se creó una oferta académica con sección.");
        flash.addFlashAttribute("success", "La nueva vacante fue creada.");
        return "redirect:/admin/vacantes?level=" + form.getEducationLevel().name();
    }

    private Grade gradeFrom(EducationLevel level, String label) {
        if (level == EducationLevel.PREUNIVERSITARIO) return Grade.PREUNIVERSITARIO;
        String wanted = normalizeGradeLabel(label);
        return java.util.Arrays.stream(Grade.values())
                .filter(g -> g != Grade.PREUNIVERSITARIO && g.getLevel().equalsIgnoreCase(level.getLabel()))
                .filter(g -> normalizeGradeLabel(g.getLabel()).equals(wanted)
                        || firstNumber(normalizeGradeLabel(g.getLabel())).equals(firstNumber(wanted)))
                .findFirst().orElse(null);
    }

    private String firstNumber(String value) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(value == null ? "" : value);
        return matcher.find() ? matcher.group() : "";
    }

    private String normalizeGradeLabel(String value) {
        String wanted = java.text.Normalizer.normalize(value == null ? "" : value, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().replace('º', ' ').replace('°', ' ')
                .replaceAll("[^a-z0-9]+", " ").trim();
        wanted = wanted.replaceAll("\\b(primer|primero)\\b", "1")
                .replaceAll("\\b(segundo|segunda)\\b", "2")
                .replaceAll("\\b(tercer|tercero|tercera)\\b", "3")
                .replaceAll("\\b(cuarto|cuarta)\\b", "4")
                .replaceAll("\\b(quinto|quinta)\\b", "5")
                .replaceAll("\\b(sexto|sexta)\\b", "6")
                .replaceAll("\\b(\\d+)(er|do|ro|to|vo|mo)\\b", "$1");
        return wanted.replaceAll("\\bde\\b", "").replaceAll("\\bgrado\\b", "").replaceAll("\\s+", " ").trim();
    }

    @PostMapping("/vacantes/{id}")
    @Transactional
    public String updateOffer(@PathVariable Long id, @RequestParam int capacity,
                              @RequestParam(required = false) String availableFrom,
                              @RequestParam(required = false) String availableUntil,
                              @RequestParam(defaultValue = "false") boolean active, Principal principal,
                              RedirectAttributes flash) {
        UserAccount actor = requireAdmin(principal);
        AcademicOffer offer = offers.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la oferta."));
        if (capacity < 0 || capacity > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cupo debe estar entre 0 y 10000.");
        }
        if (offers.countApproved(id) > capacity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El cupo no puede ser menor que las solicitudes ya aprobadas.");
        }
        LocalDateTime from = parseDate(availableFrom, "La fecha de apertura no es válida.");
        LocalDateTime until = parseDate(availableUntil, "La fecha de cierre no es válida.");
        if (from != null && until != null && !from.isBefore(until)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La apertura debe ser anterior al cierre.");
        }
        offer.setCapacity(capacity); offer.setAvailableFrom(from); offer.setAvailableUntil(until);
        offer.setActive(active); offers.saveAndFlush(offer);
        audit.recordAfterCommit(actor.getEmail(), "OFERTA_ACTUALIZADA", id.toString(),
                "Cambios: cupo=" + capacity + ", activa=" + active + ", apertura=" + from + ", cierre=" + until + ".");
        flash.addFlashAttribute("success", "La oferta académica fue actualizada.");
        return "redirect:/admin/vacantes";
    }

    @GetMapping("/reportes")
    public String reports(Principal principal, Model model) {
        requireAdmin(principal);
        var all = applications.findAllByOrderByCreatedAtDesc();
        model.addAttribute("applications", all);
        model.addAttribute("total", all.size());
        model.addAttribute("sent", all.stream().filter(a -> a.getStatus()==ApplicationStatus.ENVIADA).count());
        model.addAttribute("approved", all.stream().filter(a -> a.getStatus()==ApplicationStatus.APROBADA).count());
        model.addAttribute("rejected", all.stream().filter(a -> a.getStatus()==ApplicationStatus.RECHAZADA).count());
        model.addAttribute("pageTitle", "Reportes");
        return "admin/reports";
    }

    private LocalDateTime parseDate(String value, String message) {
        if (value == null || value.isBlank()) return null;
        try { return LocalDateTime.parse(value); }
        catch (RuntimeException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    }

    @GetMapping("/usuarios")
    public String users(Principal principal, Model model) {
        requireAdmin(principal);
        model.addAttribute("users", users.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("pageTitle", "Usuarios");
        return "admin/users";
    }

    @PostMapping("/usuarios/{id}/estado")
    @Transactional
    public String toggle(@PathVariable Long id, @RequestParam boolean enabled,
                         Principal principal, RedirectAttributes flash) {
        UserAccount actor = requireAdmin(principal);
        UserAccount target = users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la cuenta."));
        if (target.getId().equals(actor.getId()) || target.getRole() != Role.APODERADO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Desde esta pantalla solo puedes cambiar el estado de cuentas de apoderados.");
        }
        target.setEnabled(enabled);
        users.saveAndFlush(target);
        audit.recordAfterCommit(actor.getEmail(), enabled ? "CUENTA_ACTIVADA" : "CUENTA_DESACTIVADA",
                target.getId().toString(), "Se actualizó el estado de una cuenta de apoderado.");
        flash.addFlashAttribute("success", enabled ? "La cuenta fue activada." : "La cuenta fue desactivada.");
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/auditoria")
    public String audit(@RequestParam(required=false,defaultValue="") String action,
                        @RequestParam(required=false,defaultValue="") String level,
                        Principal principal, Model model) {
        requireAdmin(principal);
        var events = audits.findTop150ByOrderByCreatedAtDesc().stream()
                .filter(event -> action.isBlank() || event.getAction().equals(action))
                .filter(event -> level.isBlank() || event.getLevel().equals(level))
                .toList();
        model.addAttribute("events", events);
        model.addAttribute("actionFilter", action);
        model.addAttribute("levelFilter", level);
        model.addAttribute("pageTitle", "Registro de actividad");
        return "admin/audit";
    }

    private UserAccount requireAdmin(Principal principal) {
        UserAccount actor = users.findByEmailIgnoreCase(principal.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes acceso a esta sección."));
        if (!actor.isEnabled() || actor.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes acceso a esta sección.");
        }
        return actor;
    }
}
