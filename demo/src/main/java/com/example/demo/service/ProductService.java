package com.example.demo.service;

import com.example.demo.model.Product;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductService {

    private final List<Product> listProduct = new ArrayList<>();

    public ProductService(CategoryService categoryService) {
        Product p1 = new Product();
        p1.setId(1);
        p1.setName("MacBook Air M3");
        p1.setPrice(27990000L);
        p1.setCategory(categoryService.get(1));
        listProduct.add(p1);

        Product p2 = new Product();
        p2.setId(2);
        p2.setName("Tai nghe Bluetooth");
        p2.setPrice(1290000L);
        p2.setCategory(categoryService.get(2));
        listProduct.add(p2);
    }

    public List<Product> getAll() {
        return listProduct;
    }

    public List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        return listProduct.stream()
                .filter(product -> product.getName() != null && product.getName().toLowerCase().contains(normalizedKeyword))
                .collect(Collectors.toList());
    }

    public Product get(Integer id) {
        return listProduct.stream().filter(product -> product.getId().equals(id)).findFirst().orElse(null);
    }

    public void add(Product newProduct) {
        int maxId = listProduct.stream().mapToInt(Product::getId).max().orElse(0);
        newProduct.setId(maxId + 1);
        listProduct.add(newProduct);
    }

    public void update(Product editProduct) {
        Product found = get(editProduct.getId());
        if (found == null) {
            return;
        }
        found.setName(editProduct.getName());
        found.setPrice(editProduct.getPrice());
        found.setCategory(editProduct.getCategory());
        if (editProduct.getImage() != null) {
            found.setImage(editProduct.getImage());
        }
    }

    public void delete(Integer id) {
        listProduct.removeIf(product -> product.getId().equals(id));
    }

    public void updateImage(Product product, MultipartFile imageProduct) {
        if (imageProduct == null || imageProduct.isEmpty()) {
            return;
        }

        String contentType = imageProduct.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tep tai len khong phai la hinh anh");
        }

        try {
            Path dirImages = Paths.get("src/main/resources/static/images");
            if (!Files.exists(dirImages)) {
                Files.createDirectories(dirImages);
            }

            String originalFileName = imageProduct.getOriginalFilename();
            String newFileName = UUID.randomUUID() + "_" + (originalFileName == null ? "upload.jpg" : originalFileName);
            Path pathFileUpload = dirImages.resolve(newFileName);
            Files.copy(imageProduct.getInputStream(), pathFileUpload, StandardCopyOption.REPLACE_EXISTING);
            product.setImage(newFileName);
        } catch (IOException e) {
            throw new RuntimeException("Khong the tai len hinh anh", e);
        }
    }
}
