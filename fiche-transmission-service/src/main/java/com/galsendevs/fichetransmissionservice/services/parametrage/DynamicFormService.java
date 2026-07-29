package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormUpdateRequest;
import com.galsendevs.fichetransmissionservice.entite.parametrage.dynamicForm.DynamicForm;
import com.galsendevs.fichetransmissionservice.repository.parametrage.dynamicForm.DynamicFormRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DynamicFormService {

    private final DynamicFormRepository repo;

    public DynamicFormService(DynamicFormRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<DynamicForm> listAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<DynamicForm> listByCode(String formCode) {
        return repo.findByFormCodeOrderByCreatedAtDesc(formCode);
    }

    @Transactional(readOnly = true)
    public DynamicForm get(String id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("FORM_NOT_FOUND"));
    }

    @Transactional
    public DynamicForm create(String user, FormCreateRequest req) {
        if (req.formCode() == null || req.formCode().isBlank())
            throw new IllegalArgumentException("FORM_CODE_REQUIRED");
        if (req.version() == null || req.version().isBlank()) throw new IllegalArgumentException("VERSION_REQUIRED");
        if (req.name() == null || req.name().isBlank()) throw new IllegalArgumentException("NAME_REQUIRED");
        if (req.schemaJson() == null || req.schemaJson().isBlank())
            throw new IllegalArgumentException("SCHEMA_REQUIRED");

        repo.findByFormCodeAndVersion(req.formCode(), req.version())
                .ifPresent(x -> {
                    throw new IllegalArgumentException("FORM_VERSION_ALREADY_EXISTS");
                });

        DynamicForm f = new DynamicForm();
        f.setFormCode(req.formCode());
        f.setVersion(req.version());
        f.setName(req.name());
        f.setDescription(req.description());
        f.setModule(req.module());
        f.setSchemaJson(req.schemaJson());
        f.setUiJson(req.uiJson());
        f.setStatus(DynamicForm.Status.DRAFT);
        f.setCreatedBy(user);
        f.setUpdatedBy(user);

        return repo.save(f);
    }

    @Transactional
    public DynamicForm update(String id, String user, FormUpdateRequest req) {
        DynamicForm f = get(id);

        if (req.name() != null && !req.name().isBlank()) f.setName(req.name());
        if (req.description() != null) f.setDescription(req.description());
        if (req.module() != null) f.setModule(req.module());
        if (req.schemaJson() != null && !req.schemaJson().isBlank()) f.setSchemaJson(req.schemaJson());
        if (req.uiJson() != null) f.setUiJson(req.uiJson());

        if (req.status() != null && !req.status().isBlank()) {
            DynamicForm.Status st = DynamicForm.Status.valueOf(req.status());
            if (st == DynamicForm.Status.ACTIVE) {
                activate(f.getFormCode(), f.getVersion(), user);
                return repo.findById(id).orElseThrow();
            }
            f.setStatus(st);
        }

        f.setUpdatedBy(user);
        return repo.save(f);
    }

    @Transactional
    public void delete(String id) {
        DynamicForm f = get(id);
        if (f.getStatus() == DynamicForm.Status.ACTIVE) {
            throw new IllegalArgumentException("CANNOT_DELETE_ACTIVE_FORM");
        }
        repo.delete(f);
    }

    @Transactional
    public void activate(String formCode, String version, String user) {
        DynamicForm target = repo.findByFormCodeAndVersion(formCode, version)
                .orElseThrow(() -> new IllegalArgumentException("FORM_NOT_FOUND"));

        repo.findByFormCodeAndStatus(formCode, DynamicForm.Status.ACTIVE)
                .ifPresent(active -> {
                    active.setStatus(DynamicForm.Status.RETIRED);
                    active.setUpdatedBy(user);
                    repo.save(active);
                });

        target.setStatus(DynamicForm.Status.ACTIVE);
        target.setUpdatedBy(user);
        repo.save(target);
    }

    @Transactional(readOnly = true)
    public DynamicForm getActive(String formCode) {
        return repo.findByFormCodeAndStatus(formCode, DynamicForm.Status.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("NO_ACTIVE_FORM"));
    }
}
