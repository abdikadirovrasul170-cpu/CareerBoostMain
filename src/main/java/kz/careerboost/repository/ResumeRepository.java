package kz.careerboost.repository;

import kz.careerboost.model.Resume;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    @EntityGraph(attributePaths = "owner")
    List<Resume> findAllByOwnerEmailOrderByIdDesc(String email);

    @EntityGraph(attributePaths = "owner")
    List<Resume> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "owner")
    List<Resume> findAllBySkillsContainingIgnoreCaseOrderByIdDesc(String skill);

    @EntityGraph(attributePaths = "owner")
    Optional<Resume> findByIdAndOwnerEmail(Long id, String email);

    @EntityGraph(attributePaths = "owner")
    Optional<Resume> findWithOwnerById(Long id);
}
