package com.shop.luxe.controller;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.shop.luxe.model.Category;
import com.shop.luxe.repository.CategoryRepository;

@Controller 
public class CategoryController {
    @Autowired 
    private CategoryRepository categoryRepository;

    @GetMapping ("/categories")
    public String getCategories(Model model){
       List<Category> clist =categoryRepository.findAll(); //= Select * from category
       model.addAttribute("cList",clist); 
       return "admin/categories";
    }
    @PostMapping ("/category/save") //for inlucde form page use postMapping
    public String addCategory(@ModelAttribute Category category){
        categoryRepository.save(category); //=insert into
        return "redirect:/categories";
    }
}
