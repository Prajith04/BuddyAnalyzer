package org.example.buddyanalyzer.Repository;

import org.example.buddyanalyzer.Model.RequestEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestEventRepository extends JpaRepository<RequestEvent, Long> {
}

