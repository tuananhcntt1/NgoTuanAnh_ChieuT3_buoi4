package com.example.demo.service;

import com.example.demo.model.Category;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final List<Category> categories = new ArrayList<>();

    public CategoryService() {
        categories.add(new Category(1, "Laptop"));
        categories.add(new Category(2, "Phu kien"));
        categories.add(new Category(3, "Dien thoai"));
    }

    public List<Category> getAll() {
        return new ArrayList<>(categories);
    }

    public Category get(Integer id) {
        return categories.stream()
                .filter(category -> category.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
