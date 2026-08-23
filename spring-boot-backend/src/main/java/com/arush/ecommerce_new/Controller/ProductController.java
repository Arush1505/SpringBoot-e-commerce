package com.arush.ecommerce_new.Controller;


import com.arush.ecommerce_new.Model.Product;
import com.arush.ecommerce_new.Service.ProdService;
import com.arush.ecommerce_new.config.ChatClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;




@RequestMapping("/api")
@CrossOrigin
@RestController
public class ProductController {
    private ProdService service;



    @Autowired
    public ProductController(ProdService service) {
        this.service = service;
    }


    @RequestMapping("/")
    public String greet()
    {
        return "Hello there";
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getlist()
    {
        List<Product> ans = service.getproducts();
        if(!(ans.isEmpty()))
        {
            return new ResponseEntity<>(ans, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getproduct(@PathVariable("id") int id)
    {
        Product ans = service.getproductbyid(id);
        if (ans!=null)
        {
            return new ResponseEntity<>(ans, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @PostMapping("/product")
    public ResponseEntity<?> addproduct(@RequestPart Product product , @RequestPart MultipartFile imageFile)
    {
        try{
            Product product1 = service.addproduct(product, imageFile);
            return new ResponseEntity<>(product1,HttpStatus.OK);
        }
        catch (Exception e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("product/{id}/image")
    public ResponseEntity<byte[]> fetch(@PathVariable int id)
    {
        Product product = service.getproductbyid(id);
        return new ResponseEntity<>(product.getImageData(),HttpStatus.OK);
    }


    @PutMapping("product/{id}")
    public ResponseEntity<?> update(@PathVariable("id") int id, @RequestPart Product product , @RequestPart MultipartFile image)
    {
        try{
            System.out.println("Above update");
        Product product1 = service.update(id, product,image);
            System.out.println("below update");
        if(product1!=null)
        {return new ResponseEntity<>(product1,HttpStatus.OK);}
        else {
            return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
        }

        }
        catch (Exception e)
        {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("product/{id}")
    public ResponseEntity<?> delete(@PathVariable int id)
    {
        try{
            service.delete_product(id);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch(Exception e)
        {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> search(@RequestParam String keyword)
    {
        List<Product> pp= service.search(keyword);
        return new ResponseEntity<>(pp , HttpStatus.OK);
    }

    @PostMapping("/product/generate-description")
    public ResponseEntity<String> generateDescription(@RequestParam String name, @RequestParam String category){

        try{
            String aiDesc = service.generateDescription(name,category);
            return new ResponseEntity<>(aiDesc, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


}