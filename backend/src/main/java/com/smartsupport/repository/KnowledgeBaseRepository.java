package com.smartsupport.repository;

import com.smartsupport.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {

    List<KnowledgeBase> findByActiveTrue();

    List<KnowledgeBase> findByCategory(String category);

    // Keyword search for RAG - searches title, content, and tags
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.active = true AND (" +
           "LOWER(kb.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(kb.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(kb.tags) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<KnowledgeBase> searchByKeyword(@Param("keyword") String keyword);

    // Multi-keyword search with relevance scoring simulation
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.active = true AND (" +
           "LOWER(kb.title) LIKE LOWER(CONCAT('%', :kw1, '%')) OR " +
           "LOWER(kb.title) LIKE LOWER(CONCAT('%', :kw2, '%')) OR " +
           "LOWER(kb.content) LIKE LOWER(CONCAT('%', :kw1, '%')) OR " +
           "LOWER(kb.content) LIKE LOWER(CONCAT('%', :kw2, '%')) OR " +
           "LOWER(kb.tags) LIKE LOWER(CONCAT('%', :kw1, '%')) OR " +
           "LOWER(kb.tags) LIKE LOWER(CONCAT('%', :kw2, '%')))")
    List<KnowledgeBase> searchByMultipleKeywords(
            @Param("kw1") String keyword1,
            @Param("kw2") String keyword2);
}
