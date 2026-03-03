package com.example.demo.controller;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String index(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("listproduct", productService.searchByName(q));
        model.addAttribute("q", q == null ? "" : q);
        return "product/products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        Product product = new Product();
        product.setCategory(new Category());
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("product") Product newProduct,
            BindingResult result,
            @RequestParam("category.id") Integer categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

        Category selectedCategory = categoryService.get(categoryId);
        if (selectedCategory == null) {
            result.rejectValue("category", "invalid.category", "Danh muc khong hop le");
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        newProduct.setCategory(selectedCategory);
        try {
            productService.updateImage(newProduct, imageProduct);
        } catch (IllegalArgumentException ex) {
            result.rejectValue("image", "invalid.image", ex.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        productService.add(newProduct);
        redirectAttributes.addFlashAttribute("message", "Them san pham thanh cong");
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Product found = productService.get(id);
        if (found == null) {
            return "error/404";
        }
        model.addAttribute("product", found);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String edit(
            @Valid @ModelAttribute("product") Product editProduct,
            BindingResult result,
            @RequestParam("category.id") Integer categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }

        Category selectedCategory = categoryService.get(categoryId);
        if (selectedCategory == null) {
            result.rejectValue("category", "invalid.category", "Danh muc khong hop le");
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        editProduct.setCategory(selectedCategory);
        try {
            productService.updateImage(editProduct, imageProduct);
        } catch (IllegalArgumentException ex) {
            result.rejectValue("image", "invalid.image", ex.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        productService.update(editProduct);
        redirectAttributes.addFlashAttribute("message", "Cap nhat san pham thanh cong");
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Xoa san pham thanh cong");
        return "redirect:/products";
    }
}
