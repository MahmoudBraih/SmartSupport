package com.smartsupport.service;

import com.smartsupport.dto.request.KnowledgeBaseRequest;
import com.smartsupport.entity.KnowledgeBase;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.KnowledgeBaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    public KnowledgeBaseService(KnowledgeBaseRepository knowledgeBaseRepository) {
        this.knowledgeBaseRepository = knowledgeBaseRepository;
    }

    public List<KnowledgeBase> getAll() {
        return knowledgeBaseRepository.findAll();
    }

    public List<KnowledgeBase> getActive() {
        return knowledgeBaseRepository.findByActiveTrue();
    }

    public KnowledgeBase getById(Long id) {
        return knowledgeBaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article KB", id));
    }

    @Transactional
    public KnowledgeBase create(KnowledgeBaseRequest request) {
        return knowledgeBaseRepository.save(KnowledgeBase.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .tags(request.getTags())
                .active(request.isActive())
                .build());
    }

    @Transactional
    public KnowledgeBase update(Long id, KnowledgeBaseRequest request) {
        KnowledgeBase kb = getById(id);
        kb.setTitle(request.getTitle());
        kb.setContent(request.getContent());
        kb.setCategory(request.getCategory());
        kb.setTags(request.getTags());
        kb.setActive(request.isActive());
        return knowledgeBaseRepository.save(kb);
    }

    @Transactional
    public void delete(Long id) {
        if (!knowledgeBaseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article KB", id);
        }
        knowledgeBaseRepository.deleteById(id);
    }

    public List<KnowledgeBase> findRelevantEntries(String query, int maxResults) {
        if (query == null || query.isBlank()) return List.of();
        List<String> keywords = Arrays.stream(query.toLowerCase().split("[\\s,!?.;:]+"))
                .filter(w -> w.length() >= 3)
                .distinct()
                .collect(Collectors.toList());
        if (keywords.isEmpty()) return List.of();
        return keywords.stream()
                .flatMap(kw -> knowledgeBaseRepository.searchByKeyword(kw).stream())
                .distinct()
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    public String buildRagContext(List<KnowledgeBase> entries) {
        if (entries.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("=== BASE DE CONNAISSANCES PERTINENTE ===\n\n");
        for (int i = 0; i < entries.size(); i++) {
            KnowledgeBase kb = entries.get(i);
            sb.append(String.format("Article %d: %s\n", i + 1, kb.getTitle()));
            sb.append(kb.getContent()).append("\n\n");
        }
        return sb.toString();
    }
}
