package com.shop.luxe.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.shop.luxe.model.Product;
import com.shop.luxe.repository.ProductRepository;
import com.shop.luxe.service.ProductService;



@Controller 
public class ProductController {
    @Autowired
    private ProductService productService;

    @Autowired 
    private ProductRepository productReposity;

    @GetMapping ("/products")
    public String getProducts(){
        return "admin/products";
    }
    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute  Product product,
         @RequestParam (value="imageFile", required = false) MultipartFile imageFile) throws IOException {
            String imageName = imageFile.getOriginalFilename();
            product.setImage(imageName);
            System.out.println("Image File Name: " + product.getImage());

            //get sku from productService
            String sku = productService.generateSku(product.getCategory().getName());
            product.setSku(sku);

            System.out.println("Product Name: " + product.getName());

            //save product
            Product savedProduct = productReposity.save(product);

            // create a directory for the product images save the image file to that directory
            String dir = "uploads/products/" + savedProduct.getId();
            Path path = Paths.get(dir);

            //check if the directory exists, if not create it
            if(!Files.exists(path)){
                Files.createDirectories(path);
            }
            
            // prepare the path to save the image file
            Path filetoPath = path.resolve(imageName);
            // copy binary image file to the path(Imagename)
            Files.copy(imageFile.getInputStream(), filetoPath ,StandardCopyOption.REPLACE_EXISTING
        );
        return "redirect:/products";
    }
}
