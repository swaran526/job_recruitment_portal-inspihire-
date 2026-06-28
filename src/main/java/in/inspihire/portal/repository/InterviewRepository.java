package in.inspihire.portal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.inspihire.portal.model.Interview;

public interface InterviewRepository
        extends JpaRepository<Interview, Long> {

    List<Interview> findByCandidateEmail(String candidateEmail);

}