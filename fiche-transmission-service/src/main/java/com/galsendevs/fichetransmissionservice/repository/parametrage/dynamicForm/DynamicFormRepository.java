package com.galsendevs.fichetransmissionservice.repository.parametrage.dynamicForm;

import com.galsendevs.fichetransmissionservice.entite.parametrage.dynamicForm.DynamicForm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DynamicFormRepository extends JpaRepository<DynamicForm, Long> {

    List<DynamicForm> findByFormCodeOrderByCreatedAtDesc(String formCode);

    Optional<DynamicForm> findByFormCodeAndVersion(String formCode, String version);

    Optional<DynamicForm> findByFormCodeAndStatus(String formCode, DynamicForm.Status status);

    List<DynamicForm> findAllByOrderByCreatedAtDesc();

    Optional<DynamicForm> findById(String id);
}
