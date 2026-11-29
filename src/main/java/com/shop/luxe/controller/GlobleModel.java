package com.shop.luxe.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.shop.luxe.model.Category;
import com.shop.luxe.repository.CategoryRepository;

@ControllerAdvice 
public class GlobleModel {
    @Autowired 
    private CategoryRepository categoryRepository;

    @ModelAttribute ("cList")
    public List<Category> getCategories(){
        return categoryRepository.findAll();
    }
}
    
    
