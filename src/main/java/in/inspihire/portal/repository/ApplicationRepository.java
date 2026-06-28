package in.inspihire.portal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.inspihire.portal.model.Application;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByCandidateEmail(String candidateEmail);

}