package aiss.gitminer.repository;

import aiss.gitminer.model.Issue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IssueRepository extends JpaRepository<Issue, String> {

    Page<Issue> findByTitle(String title, Pageable pageable);
    Page<Issue> findByState(String state, Pageable pageable);
    Page<Issue> findByAuthor_Id(String authorId, Pageable pageable);

}
