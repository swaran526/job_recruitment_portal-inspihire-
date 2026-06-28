package in.inspihire.portal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.inspihire.portal.model.SavedJob;

public interface SavedJobRepository
        extends JpaRepository<SavedJob, Long> {

    List<SavedJob> findByCandidateEmail(String candidateEmail);

}