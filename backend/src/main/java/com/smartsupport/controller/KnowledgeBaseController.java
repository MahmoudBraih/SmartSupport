package com.smartsupport.controller;

import com.smartsupport.dto.request.KnowledgeBaseRequest;
import com.smartsupport.entity.KnowledgeBase;
import com.smartsupport.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge-base")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeBaseController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @GetMapping
    public ResponseEntity<List<KnowledgeBase>> getAll() {
        return ResponseEntity.ok(knowledgeBaseService.getActive());
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<KnowledgeBase>> getAllIncludingInactive() {
        return ResponseEntity.ok(knowledgeBaseService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeBase> getById(@PathVariable Long id) {
        return ResponseEntity.ok(knowledgeBaseService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<KnowledgeBase>> search(@RequestParam String query) {
        return ResponseEntity.ok(knowledgeBaseService.findRelevantEntries(query, 10));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<KnowledgeBase> create(@Valid @RequestBody KnowledgeBaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeBaseService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<KnowledgeBase> update(@PathVariable Long id,
                                                 @Valid @RequestBody KnowledgeBaseRequest request) {
        return ResponseEntity.ok(knowledgeBaseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        knowledgeBaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
