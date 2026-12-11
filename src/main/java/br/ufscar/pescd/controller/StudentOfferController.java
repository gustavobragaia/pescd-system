package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.DocumentationForm;
import br.ufscar.pescd.dto.ReportForm;
import br.ufscar.pescd.dto.WorkPlanForm;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.service.StudentOfferService;
import br.ufscar.pescd.storage.PdfDownload;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/aluno/ofertas")
public class StudentOfferController {

    // Nomes usados mais de uma vez (Sonar java:S1192): um erro de digitação
    // num deles quebraria a tela sem erro de compilação.
    private static final String ENROLLMENT = "enrollment";
    private static final String WORK_PLAN = "workPlan";
    private static final String LOGS = "logs";
    private static final String PROFESSORS = "professors";
    private static final String SUCCESS_MESSAGE = "successMessage";
    private static final String ERROR_MESSAGE = "errorMessage";
    private static final String VIEW_PLANO = "aluno/offers/plano";
    private static final String VIEW_DOCUMENTACAO = "aluno/offers/documentacao";
    private static final String VIEW_RELATORIO = "aluno/offers/relatorio";
    private static final String REDIRECT_DETALHES = "redirect:/aluno/ofertas/";

    private final StudentOfferService studentOfferService;
    private final PdfDownload pdfDownload;

    public StudentOfferController(
            StudentOfferService studentOfferService,
            PdfDownload pdfDownload
    ) {
        this.studentOfferService = studentOfferService;
        this.pdfDownload = pdfDownload;
    }


    @GetMapping
    public String listEnrollments(Authentication authentication, Model model) {
        model.addAttribute("enrollments",
                studentOfferService.findStudentEnrollments(authentication.getName()));
        return "aluno/offers/list";
    }

    @GetMapping("/{id}")
    public String enrollmentDetails(@PathVariable Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        model.addAttribute(WORK_PLAN, studentOfferService.getWorkPlan(enrollment));
        model.addAttribute("documentation", studentOfferService.getDocumentation(enrollment));
        model.addAttribute("report", studentOfferService.getReport(enrollment));
        model.addAttribute(LOGS, studentOfferService.getStatusLogs(enrollment));
        return "aluno/offers/details";
    }


    @GetMapping("/{id}/plano")
    public String workPlanForm(@PathVariable Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        model.addAttribute(PROFESSORS, studentOfferService.listProfessors());
        if (!model.containsAttribute("workPlanForm")) {
            model.addAttribute("workPlanForm", new WorkPlanForm());
        }
        return VIEW_PLANO;
    }

    @PostMapping("/{id}/plano")
    public String submitWorkPlan(
            @PathVariable Long id,
            @Valid @ModelAttribute("workPlanForm") WorkPlanForm workPlanForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderWorkPlanForm(id, authentication, model);
        }
        try {
            studentOfferService.submitWorkPlan(id, authentication.getName(), workPlanForm);
            redirectAttributes.addFlashAttribute(SUCCESS_MESSAGE, "Plano de trabalho enviado com sucesso.");
            return REDIRECT_DETALHES + id;
        } catch (IllegalArgumentException ex) {
            model.addAttribute(ERROR_MESSAGE, ex.getMessage());
            return renderWorkPlanForm(id, authentication, model);
        }
    }

    private String renderWorkPlanForm(Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        model.addAttribute(PROFESSORS, studentOfferService.listProfessors());
        return VIEW_PLANO;
    }


    @GetMapping("/{id}/documentacao")
    public String documentationForm(@PathVariable Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        if (!model.containsAttribute("documentationForm")) {
            model.addAttribute("documentationForm", new DocumentationForm());
        }
        return VIEW_DOCUMENTACAO;
    }

    @PostMapping("/{id}/documentacao")
    public String submitDocumentation(
            @PathVariable Long id,
            @Valid @ModelAttribute("documentationForm") DocumentationForm documentationForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(ENROLLMENT,
                    studentOfferService.getEnrollment(id, authentication.getName()));
            return VIEW_DOCUMENTACAO;
        }
        try {
            studentOfferService.submitDocumentation(id, authentication.getName(), documentationForm);
            redirectAttributes.addFlashAttribute(SUCCESS_MESSAGE, "Documentação enviada com sucesso.");
            return REDIRECT_DETALHES + id;
        } catch (IllegalArgumentException ex) {
            model.addAttribute(ERROR_MESSAGE, ex.getMessage());
            model.addAttribute(ENROLLMENT,
                    studentOfferService.getEnrollment(id, authentication.getName()));
            return VIEW_DOCUMENTACAO;
        }
    }


    @GetMapping("/{id}/relatorio")
    public String reportForm(@PathVariable Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        model.addAttribute(WORK_PLAN, studentOfferService.getWorkPlan(enrollment));
        model.addAttribute(LOGS, studentOfferService.getStatusLogs(enrollment));
        if (!model.containsAttribute("reportForm")) {
            model.addAttribute("reportForm", new ReportForm());
        }
        return VIEW_RELATORIO;
    }

    @PostMapping("/{id}/relatorio")
    public String submitReport(
            @PathVariable Long id,
            @Valid @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderReportForm(id, authentication, model);
        }
        try {
            studentOfferService.submitReport(id, authentication.getName(), reportForm);
            redirectAttributes.addFlashAttribute(SUCCESS_MESSAGE, "Relatório final enviado com sucesso.");
            return REDIRECT_DETALHES + id;
        } catch (IllegalArgumentException ex) {
            model.addAttribute(ERROR_MESSAGE, ex.getMessage());
            return renderReportForm(id, authentication, model);
        }
    }

    private String renderReportForm(Long id, Authentication authentication, Model model) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        model.addAttribute(ENROLLMENT, enrollment);
        model.addAttribute(WORK_PLAN, studentOfferService.getWorkPlan(enrollment));
        model.addAttribute(LOGS, studentOfferService.getStatusLogs(enrollment));
        return VIEW_RELATORIO;
    }


    @GetMapping("/{id}/plano/arquivo")
    public ResponseEntity<byte[]> downloadWorkPlan(@PathVariable Long id, Authentication authentication) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        return pdfDownload.inline(studentOfferService.getWorkPlan(enrollment));
    }

    @GetMapping("/{id}/documentacao/arquivo")
    public ResponseEntity<byte[]> downloadDocumentation(@PathVariable Long id, Authentication authentication) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        return pdfDownload.inline(studentOfferService.getDocumentation(enrollment));
    }

    @GetMapping("/{id}/relatorio/arquivo")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id, Authentication authentication) {
        OfferStudent enrollment = studentOfferService.getEnrollment(id, authentication.getName());
        return pdfDownload.inline(studentOfferService.getReport(enrollment));
    }
}
