package pe.edu.vacantes.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import pe.edu.vacantes.model.ApplicationAttachment;
import pe.edu.vacantes.model.ApplicationQuote;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.vacantes.model.ApplicationStatus;
import pe.edu.vacantes.model.EducationLevel;
import pe.edu.vacantes.model.AcademicOffer;
import pe.edu.vacantes.model.SchoolApplication;
import pe.edu.vacantes.exception.BusinessException;
import pe.edu.vacantes.exception.InvalidApplicationStateException;
import pe.edu.vacantes.dto.ApplicationForm;
import pe.edu.vacantes.repository.AcademicOfferRepository;
import pe.edu.vacantes.service.ApplicationService;

@Controller
@RequestMapping("/solicitudes")
public class ApplicationController {

    private final ApplicationService service;
    private final AcademicOfferRepository offers;

    public ApplicationController(ApplicationService service, AcademicOfferRepository offers) {
        this.service = service;
        this.offers = offers;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        List<SchoolApplication> applications = service.listForGuardian(principal.getName());
        model.addAttribute("applications", applications);
        model.addAttribute("total", applications.size());
        model.addAttribute("pending", applications.stream().filter(SchoolApplication::isWithdrawable).count());
        model.addAttribute("approved", applications.stream()
                .filter(application -> application.getStatus() == ApplicationStatus.APROBADA).count());
        model.addAttribute("pageTitle", "Mis solicitudes");
        return "guardian/list";
    }

    @GetMapping("/nueva")
    public String newApplication(Model model) {
        model.addAttribute("applicationForm", new ApplicationForm());
        return form(model, false, null);
    }

    @PostMapping("/nueva")
    public String create(@Valid @ModelAttribute("applicationForm") ApplicationForm applicationForm,
                         BindingResult errors, Principal principal, Model model,
                         RedirectAttributes flash) {
        fillLegacyEducationLevel(applicationForm);
        if (errors.hasErrors()) {
            return form(model, false, null);
        }
        try {
            SchoolApplication application = service.create(applicationForm, principal.getName());
            flash.addFlashAttribute("success",
                    "Tu solicitud fue enviada. Puedes consultar su estado desde esta página.");
            return "redirect:/solicitudes/" + application.getId();
        } catch (BusinessException exception) {
            throw exception;
        } catch (IllegalArgumentException exception) {
            errors.reject("application.invalid", exception.getMessage());
            return form(model, false, null);
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Principal principal, Model model) {
        SchoolApplication application = service.getForGuardian(id, principal.getName());
        model.addAttribute("schoolApplication", application);
        model.addAttribute("history", service.history(id));
        model.addAttribute("attachments", service.attachments(id, principal.getName(), false));
        model.addAttribute("quote", service.quoteForView(id, principal.getName(), false));
        model.addAttribute("staffView", false);
        model.addAttribute("pageTitle", application.getReference());
        return "application/detail";
    }

    @PostMapping("/{id}/cotizacion/respuesta")
    public String quoteResponse(@PathVariable String id,@RequestParam boolean accept,Principal principal,RedirectAttributes flash) {
        service.respondQuote(id,accept,principal.getName()); flash.addFlashAttribute("success",accept?"Aceptaste la cotización y el cupo.":"Rechazaste la propuesta económica."); return "redirect:/solicitudes/"+id;
    }

    @PostMapping("/{id}/adjuntos")
    public String upload(@PathVariable String id, @RequestParam String documentType, @RequestParam MultipartFile file,
                         Principal principal, RedirectAttributes flash) {
        service.addAttachment(id,file,documentType,principal.getName());
        flash.addFlashAttribute("success","El documento fue adjuntado a la solicitud.");
        return "redirect:/solicitudes/" + id;
    }

    @GetMapping("/{id}/adjuntos/{attachmentId}")
    public ResponseEntity<byte[]> download(@PathVariable String id,@PathVariable String attachmentId,Principal principal) {
        ApplicationAttachment a=service.attachmentForView(id,attachmentId,principal.getName(),false);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(a.getContentType())).header("Content-Disposition","inline; filename=\""+a.getFileName()+"\"").body(a.getContent());
    }

    @GetMapping("/{id}/editar")
    public String edit(@PathVariable String id, Principal principal, Model model) {
        SchoolApplication application = service.getForGuardian(id, principal.getName());
        if (!application.isEditable()) {
            throw new InvalidApplicationStateException(InvalidApplicationStateException.Reason.NOT_EDITABLE);
        }
        ApplicationForm applicationForm = new ApplicationForm();
        applicationForm.setOfferId(application.getOffer().getId());
        applicationForm.setEducationLevel(application.getOffer().getEducationLevel());
        applicationForm.setStudentFirstNames(application.getStudentFirstNames());
        applicationForm.setStudentLastNames(application.getStudentLastNames());
        applicationForm.setStudentDocument(application.getStudentDocument());
        applicationForm.setBirthDate(application.getBirthDate());
        applicationForm.setGuardianMessage(application.getGuardianMessage());
        applicationForm.setVersion(application.getVersion());
        model.addAttribute("applicationForm", applicationForm);
        return form(model, true, id);
    }

    @PostMapping("/{id}/editar")
    public String update(@PathVariable String id,
                         @Valid @ModelAttribute("applicationForm") ApplicationForm applicationForm,
                         BindingResult errors, Principal principal, Model model,
                         RedirectAttributes flash) {
        // Check ownership before returning a form with validation errors, too.
        service.getForGuardian(id, principal.getName());
        fillLegacyEducationLevel(applicationForm);
        if (errors.hasErrors()) {
            return form(model, true, id);
        }
        try {
            service.update(id, applicationForm, principal.getName());
            flash.addFlashAttribute("success", "Los cambios fueron enviados a admisiones.");
            return "redirect:/solicitudes/" + id;
        } catch (BusinessException exception) {
            throw exception;
        } catch (IllegalArgumentException exception) {
            errors.reject("application.invalid", exception.getMessage());
            return form(model, true, id);
        }
    }

    @PostMapping("/{id}/retirar")
    public String withdraw(@PathVariable String id, @RequestParam Long version,
                           Principal principal, RedirectAttributes flash) {
        service.withdraw(id, version, principal.getName());
        flash.addFlashAttribute("success", "La solicitud fue retirada.");
        return "redirect:/solicitudes/" + id;
    }

    private String form(Model model, boolean editing, String id) {
        model.addAttribute("offers", offers.findByActiveTrueOrderByIdAsc());
        model.addAttribute("educationLevels", EducationLevel.values());
        model.addAttribute("editing", editing);
        model.addAttribute("applicationId", id);
        model.addAttribute("pageTitle", editing ? "Actualizar solicitud" : "Nueva solicitud");
        model.addAttribute("formAction", editing
                ? "/solicitudes/" + id + "/editar" : "/solicitudes/nueva");
        return "guardian/form";
    }

    private void fillLegacyEducationLevel(ApplicationForm form) {
        if (form.getEducationLevel() == null && form.getOfferId() != null) {
            offers.findById(form.getOfferId()).map(AcademicOffer::getEducationLevel)
                    .ifPresent(form::setEducationLevel);
        }
    }
}
