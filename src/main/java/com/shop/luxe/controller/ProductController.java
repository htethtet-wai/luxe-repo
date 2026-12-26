package com.shop.luxe.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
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

    @GetMapping("/products")
    public String getProducts() {
        return "admin/products";
    }

    // form submission for saving product we use PostMapping and we use
    // @ModelAttribute to bind the form data to the Product object. We also use
    // @RequestParam to get the image file from the form submission. We then save
    // the product to the database and save the image file to the server.
    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute Product product,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {

        Product existingProduct = product.getId() != 0 ? productReposity.findById(product.getId()).orElse(null) : null;

        // SKU generation logic: if the product is new, we generate a new SKU based on
        // the category name. If the product is existing, we keep the existing SKU.
        if (existingProduct == null) {
            // get sku from productService
            String sku = productService.generateSku(product.getCategory().getName());
            product.setSku(sku);
        } else {
            product.setSku(existingProduct.getSku());
        }

        // Image file handling logic: if the image file is not null and not empty, we
        // set the image name to the product object. We then save the product to the
        // database and save the image file to the server.
        // Keep ols image if no new image is uploaded
        if (existingProduct != null && imageFile.isEmpty()) {
            product.setImage(existingProduct.getImage());
        }
        // save product
        Product savedProduct = productReposity.save(product);

        // Image file handling logic: if the image file is not null and not empty, we
        // set the image name to the product object.
        // We then save the product to the database and save the image file to the
        // server.
        if (!imageFile.isEmpty()) {
            // create a directory for the product images save the image file to that
            // directory
            String dir = "uploads/products/" + savedProduct.getId();
            Path UploadPath = Paths.get(dir);

            // check if the directory exists, if not create it
            if (!Files.exists(UploadPath)) {
                Files.createDirectories(UploadPath);
            }
            // Delete privious image if exists
            Files.list(UploadPath).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // File to string
            String imageName = imageFile.getOriginalFilename();

            // save the image name to the product object
            savedProduct.setImage(imageName);
            productReposity.save(savedProduct);

            // prepare the path to save the image file
            Path filetoPath = UploadPath.resolve(imageName);
            // copy binary image file to the path(Imagename)
            Files.copy(imageFile.getInputStream(), filetoPath, StandardCopyOption.REPLACE_EXISTING);
        }
        return "redirect:/products";
    }
    // delete product by id
    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id) {
        productReposity.deleteById(id);
        return "redirect:/products";
    }
    // view product in user page
    @GetMapping({"/shop","/products.html"})
    public String viewShop(){
        return "user/products";//user/products.html
    }

    @GetMapping({"/product","/product.html"})
    public  String viewSingleProduct(@RequestParam Integer id, Model model){
        Product product=productReposity.findById(id).orElse(null);
        model.addAttribute("product",product);
        return "user/product";
    }
}
