package in.inspihire.portal;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import in.inspihire.portal.model.Application;
import in.inspihire.portal.model.Interview;
import in.inspihire.portal.model.Job;
import in.inspihire.portal.model.OfferLetter;
import in.inspihire.portal.model.SavedJob;
import in.inspihire.portal.model.User;
import in.inspihire.portal.repository.ApplicationRepository;
import in.inspihire.portal.repository.InterviewRepository;
import in.inspihire.portal.repository.JobRepository;
import in.inspihire.portal.repository.UserRepository;
import in.inspihire.portal.service.OfferLetterService;
import in.inspihire.portal.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private OfferLetterService offerLetterService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String home() {
        return "login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user) {
        userService.saveUser(user);
        return "redirect:/register?success";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            @RequestParam String role,
                            HttpSession session,
                            Model model) {

        User user = userService.loginUser(email, password, role);

        if (user == null) {
            model.addAttribute("error", "Invalid email, password or role");
            return "login";
        }

        session.setAttribute("loggedInUser", user);

        if ("HR".equalsIgnoreCase(user.getRole())) {
            return "redirect:/hr-dashboard";
        }

        return "redirect:/candidate-dashboard";
    }

    @GetMapping("/hr-dashboard")
    public String hrDashboard(Model model) {
        model.addAttribute("jobs", jobRepository.findAll());
        model.addAttribute("applications", applicationRepository.findAll());
        model.addAttribute("interviews", interviewRepository.findAll());
        model.addAttribute("offerLetters", userService.getAllOfferLetters());
        return "hr-dashboard";
    }

    @GetMapping("/candidate-dashboard")
    public String candidateDashboard(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("jobs", jobRepository.findAll());
        model.addAttribute("applications", applicationRepository.findAll());
        model.addAttribute("interviews", interviewRepository.findAll());
        model.addAttribute("offerLetters", userService.getAllOfferLetters());

        return "candidate-dashboard";
    }

    @PostMapping("/post-job")
    public String postJob(@ModelAttribute Job job) {
        jobRepository.save(job);
        return "redirect:/hr-dashboard";
    }

    @GetMapping("/delete-job/{id}")
    public String deleteJob(@PathVariable Long id) {
        jobRepository.deleteById(id);
        return "redirect:/hr-dashboard";
    }

    @PostMapping("/apply-job/{id}")
    public String applyJob(@PathVariable Long id,
                           @RequestParam("resumeFile") MultipartFile resumeFile,
                           HttpSession session) throws Exception {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        Job job = jobRepository.findById(id).orElse(null);

        if (job == null) {
            return "redirect:/candidate-dashboard";
        }

        String uploadDir = "uploads/";
        Files.createDirectories(Paths.get(uploadDir));

        String fileName = System.currentTimeMillis() + "_" + resumeFile.getOriginalFilename();
        Path filePath = Paths.get(uploadDir + fileName);
        Files.write(filePath, resumeFile.getBytes());

        Application application = new Application();
        application.setCandidateName(user.getFullName());
        application.setCandidateEmail(user.getEmail());
        application.setJobTitle(job.getTitle());
        application.setCompany(job.getCompany());
        application.setResume(fileName);
        application.setStatus("Pending");

        applicationRepository.save(application);

        return "redirect:/candidate-dashboard?applied";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Long id,
                               @RequestParam String status) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application != null) {
            application.setStatus(status);
            applicationRepository.save(application);
        }

        return "redirect:/hr-dashboard";
    }

    @GetMapping("/approve-application/{id}")
    public String approveApplication(@PathVariable Long id) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application != null) {
            application.setStatus("Approved");
            applicationRepository.save(application);
        }

        return "redirect:/hr-dashboard";
    }

    @GetMapping("/reject-application/{id}")
    public String rejectApplication(@PathVariable Long id) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application != null) {
            application.setStatus("Rejected");
            applicationRepository.save(application);
        }

        return "redirect:/hr-dashboard";
    }

    @PostMapping("/schedule-interview")
    public String scheduleInterviewManual(@RequestParam String candidateName,
                                          @RequestParam String candidateEmail,
                                          @RequestParam String jobTitle,
                                          @RequestParam String interviewDate,
                                          @RequestParam String interviewTime,
                                          @RequestParam String interviewMode,
                                          @RequestParam String meetingLink) {

        Interview interview = new Interview();
        interview.setCandidateName(candidateName);
        interview.setCandidateEmail(candidateEmail);
        interview.setJobTitle(jobTitle);
        interview.setInterviewDate(interviewDate);
        interview.setInterviewTime(interviewTime);
        interview.setInterviewMode(interviewMode);
        interview.setMeetingLink(meetingLink);

        interviewRepository.save(interview);

        return "redirect:/hr-dashboard";
    }

    @PostMapping("/schedule-interview/{id}")
    public String scheduleInterviewByApplication(@PathVariable Long id,
                                                 @RequestParam String interviewDate,
                                                 @RequestParam String interviewTime,
                                                 @RequestParam String interviewMode,
                                                 @RequestParam String meetingLink) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application == null) {
            return "redirect:/hr-dashboard";
        }

        Interview interview = new Interview();
        interview.setCandidateName(application.getCandidateName());
        interview.setCandidateEmail(application.getCandidateEmail());
        interview.setJobTitle(application.getJobTitle());
        interview.setInterviewDate(interviewDate);
        interview.setInterviewTime(interviewTime);
        interview.setInterviewMode(interviewMode);
        interview.setMeetingLink(meetingLink);

        interviewRepository.save(interview);

        application.setStatus("Interview Scheduled");
        applicationRepository.save(application);

        return "redirect:/hr-dashboard";
    }

    @GetMapping("/generate-offer-letter/{id}")
    public void generateOfferLetterByApplication(@PathVariable Long id,
                                                 HttpServletResponse response) throws Exception {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application == null) {
            response.sendRedirect("/hr-dashboard");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=offer-letter-" + application.getCandidateName() + ".pdf"
        );

        String html = """
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            padding: 40px;
                            color: #222;
                        }
                        .box {
                            border: 2px solid #222;
                            padding: 35px;
                        }
                        h1 {
                            text-align: center;
                            color: #0d6efd;
                        }
                        p {
                            font-size: 15px;
                            line-height: 1.7;
                        }
                        .date {
                            text-align: right;
                        }
                        .footer {
                            margin-top: 60px;
                        }
                    </style>
                </head>
                <body>
                    <div class="box">
                        <h1>Offer Letter</h1>

                        <p class="date">Date: %s</p>

                        <p>Dear <b>%s</b>,</p>

                        <p>
                            Congratulations! We are pleased to offer you the position of
                            <b>%s</b> at <b>%s</b>.
                        </p>

                        <p>
                            Your application has been reviewed and selected by our HR team.
                            We believe your skills and profile are suitable for this role.
                        </p>

                        <p>
                            Kindly accept this offer and contact the HR department for further joining formalities.
                        </p>

                        <div class="footer">
                            <p><b>Regards,</b></p>
                            <p>HR Team</p>
                            <p>InspiHire</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(
                LocalDate.now(),
                application.getCandidateName(),
                application.getJobTitle(),
                application.getCompany()
        );

        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.withHtmlContent(html, null);
        builder.toStream(response.getOutputStream());
        builder.run();
        response.getOutputStream().flush();
    }

    @PostMapping("/generate-offer")
    public String generateOffer(@RequestParam String candidateName,
                                @RequestParam String jobTitle,
                                @RequestParam String company,
                                @RequestParam String salary,
                                @RequestParam String joiningDate) {

        String fileName = offerLetterService.generateOfferLetter(
                candidateName,
                jobTitle,
                company,
                salary,
                joiningDate
        );

        if (fileName != null) {
            OfferLetter offerLetter = new OfferLetter();

            offerLetter.setCandidateName(candidateName);
            offerLetter.setJobTitle(jobTitle);
            offerLetter.setCompany(company);
            offerLetter.setSalary(salary);
            offerLetter.setJoiningDate(joiningDate);
            offerLetter.setFileName(fileName);

            userService.saveOfferLetter(offerLetter);
        }

        return "redirect:/hr-dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "profile";
    }

    @PostMapping("/save-job")
    public String saveJobForCandidate(@ModelAttribute SavedJob savedJob) {

        userService.saveSavedJob(savedJob);

        return "redirect:/candidate-dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}