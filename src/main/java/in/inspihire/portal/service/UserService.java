package in.inspihire.portal.service;

import in.inspihire.portal.model.Application;
import in.inspihire.portal.model.Interview;
import in.inspihire.portal.model.Job;
import in.inspihire.portal.model.OfferLetter;
import in.inspihire.portal.model.SavedJob;
import in.inspihire.portal.model.User;

import in.inspihire.portal.repository.ApplicationRepository;
import in.inspihire.portal.repository.InterviewRepository;
import in.inspihire.portal.repository.JobRepository;
import in.inspihire.portal.repository.OfferLetterRepository;
import in.inspihire.portal.repository.SavedJobRepository;
import in.inspihire.portal.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Autowired
    private OfferLetterRepository offerLetterRepository;

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User loginUser(String email, String password, String role) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null &&
                user.getPassword().equals(password) &&
                user.getRole().equals(role)) {
            return user;
        }

        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Job saveJob(Job job) {
        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    public List<Job> searchJobs(String keyword) {
        return jobRepository.findByTitleContainingIgnoreCase(keyword);
    }

    public List<Job> filterByCompany(String company) {
        return jobRepository.findByCompanyContainingIgnoreCase(company);
    }

    public List<Job> filterByLocation(String location) {
        return jobRepository.findByLocationContainingIgnoreCase(location);
    }

    public Application saveApplication(Application application) {
        return applicationRepository.save(application);
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<Application> getApplicationsByEmail(String email) {
        return applicationRepository.findByCandidateEmail(email);
    }

    public void updateApplicationStatus(Long id, String status) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application != null) {
            application.setStatus(status);
            applicationRepository.save(application);
        }
    }

    public Interview saveInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    public List<Interview> getAllInterviews() {
        return interviewRepository.findAll();
    }

    public List<Interview> getInterviewsByEmail(String email) {
        return interviewRepository.findByCandidateEmail(email);
    }

    public SavedJob saveSavedJob(SavedJob savedJob) {
        return savedJobRepository.save(savedJob);
    }

    public List<SavedJob> getAllSavedJobs() {
        return savedJobRepository.findAll();
    }

    public List<SavedJob> getSavedJobsByEmail(String email) {
        return savedJobRepository.findByCandidateEmail(email);
    }

    public OfferLetter saveOfferLetter(OfferLetter offerLetter) {
        return offerLetterRepository.save(offerLetter);
    }

    public List<OfferLetter> getAllOfferLetters() {
        return offerLetterRepository.findAll();
    }
}