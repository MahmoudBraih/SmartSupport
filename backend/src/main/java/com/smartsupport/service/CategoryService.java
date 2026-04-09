package com.smartsupport.service;

import com.smartsupport.entity.Category;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }

    @Transactional
    public Category create(String name, String description) {
        if (categoryRepository.existsByName(name)) {
            throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà: " + name);
        }
        return categoryRepository.save(Category.builder()
                .name(name)
                .description(description)
                .build());
    }

    @Transactional
    public Category update(Long id, String name, String description) {
        Category category = getById(id);
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Catégorie", id);
        }
        categoryRepository.deleteById(id);
    }
}
