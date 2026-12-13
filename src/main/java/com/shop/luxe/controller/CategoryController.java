package com.shop.luxe.controller;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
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
        Category existingCategory = category.getId()!=0 ? categoryRepository.findById(category.getId()).orElse(null) 
        : null; //=select * from category where id=?

        if(existingCategory ==null){
            // new category
            categoryRepository.save(category); //=insert into
        }else{
            // existing category, update the fields
            existingCategory.setName(category.getName());
            existingCategory.setIcon(category.getIcon());
            existingCategory.setSlug(category.getSlug());
            existingCategory.setDescription(category.getDescription());
            categoryRepository.save(existingCategory); //=update category set name=?, icon=?, slug=?, description=? where id=?
        }

        categoryRepository.save(category); //=insert into
        return "redirect:/categories";
    }
     @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable("id") Integer id) {
        categoryRepository.deleteById(id);
        return "redirect:/categories";
    }

}
