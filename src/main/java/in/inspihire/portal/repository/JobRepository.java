package in.inspihire.portal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.inspihire.portal.model.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByTitleContainingIgnoreCase(String keyword);

    List<Job> findByCompanyContainingIgnoreCase(String company);

    List<Job> findByLocationContainingIgnoreCase(String location);

}