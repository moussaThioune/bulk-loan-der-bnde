package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.dto.parametrage.AppResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormResponseOne;
import com.galsendevs.fichetransmissionservice.dto.parametrage.dynamicForm.FormUpdateRequest;
import com.galsendevs.fichetransmissionservice.entite.parametrage.dynamicForm.DynamicForm;
import com.galsendevs.fichetransmissionservice.services.parametrage.DynamicFormService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forms")
public class DynamicFormController {

    private final DynamicFormService service;

    public DynamicFormController(DynamicFormService service) {
        this.service = service;
    }

    private String user() {
        return "system";
    } // à remplacer par user du token

    @GetMapping
    public AppResponse<List<FormResponse>> listAll() {
        var list = service.listAll().stream().map(this::toForm).toList();
        return new AppResponse<>(200, list);
    }

    @GetMapping("/code/{formCode}")
    public AppResponse<List<FormResponse>> listByCode(@PathVariable String formCode) {
        var list = service.listByCode(formCode).stream().map(this::toForm).toList();
        return new AppResponse<>(200, list);
    }

    @GetMapping("/{id}")
    public AppResponse<FormResponseOne> get(@PathVariable String id) {
        return new AppResponse<>(200, toFormOne(service.get(id)));
    }

    @GetMapping("/code/{formCode}/active")
    public AppResponse<FormResponseOne> getActive(@PathVariable String formCode) {
        return new AppResponse<>(200, toFormOne(service.getActive(formCode)));
    }

    @PostMapping
    public ResponseEntity<AppResponse<FormResponseOne>> create(@RequestBody FormCreateRequest req) {
        var f = service.create(user(), req);
        return ResponseEntity.status(201).body(new AppResponse<>(201, toFormOne(f)));
    }

    @PutMapping("/{id}")
    public AppResponse<FormResponseOne> update(@PathVariable String id, @RequestBody FormUpdateRequest req) {
        var f = service.update(id, user(), req);
        return new AppResponse<>(200, toFormOne(f));
    }

    @PostMapping("/code/{formCode}/versions/{version}/activate")
    public AppResponse<Object> activate(@PathVariable String formCode, @PathVariable String version) {
        service.activate(formCode, version, user());
        return new AppResponse<>(200, Map.of("message", "Formulaire activé", "formCode", formCode, "version", version));
    }

    @DeleteMapping("/{id}")
    public AppResponse<Object> delete(@PathVariable String id) {
        service.delete(id);
        return new AppResponse<>(200, Map.of("message", "Formulaire supprimé", "id", id));
    }

    private FormResponse toForm(DynamicForm f) {
        return new FormResponse(
                f.getId(), f.getFormCode(), f.getVersion(), f.getName(),
                f.getDescription(), f.getModule(), f.getStatus().name()
        );
    }

    private FormResponseOne toFormOne(DynamicForm f) {
        return new FormResponseOne(
                f.getId(), f.getFormCode(), f.getVersion(), f.getName(),
                f.getDescription(), f.getModule(), f.getStatus().name(),
                f.getSchemaJson(),f.getUiJson()
        );
    }
}
