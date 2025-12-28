package com.clipoteca.category;

import com.clipoteca.common.CurrentUserService;
import com.clipoteca.user.User;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public CategoryService(CategoryRepository categoryRepository, CurrentUserService currentUserService) {
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
    }

    public List<CategoryResponse> list() {
        User user = currentUserService.requireUser();
        return categoryRepository.findAllByUserIdOrderByNameAsc(user.getId())
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse create(CategoryRequest request) {
        User user = currentUserService.requireUser();
        if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), request.name())) {
            throw new ResponseStatusException(BAD_REQUEST, "Category name already exists");
        }

        Category category = new Category();
        category.setName(request.name());
        category.setUser(user);
        categoryRepository.save(category);

        return CategoryResponse.from(category);
    }

    public CategoryResponse update(UUID id, CategoryRequest request) {
        User user = currentUserService.requireUser();
        Category category = categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Category not found"));

        if (!category.getName().equalsIgnoreCase(request.name())
                && categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), request.name())) {
            throw new ResponseStatusException(BAD_REQUEST, "Category name already exists");
        }

        category.setName(request.name());
        categoryRepository.save(category);
        return CategoryResponse.from(category);
    }

    public void delete(UUID id) {
        User user = currentUserService.requireUser();
        Category category = categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Category not found"));
        categoryRepository.delete(category);
    }
}
