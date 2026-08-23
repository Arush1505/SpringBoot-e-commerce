package com.arush.ecommerce_new.Service;

import com.arush.ecommerce_new.Model.Product;
import com.arush.ecommerce_new.Repository.ProductRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import org.springframework.http.HttpHeaders;


@Service
public class ProdService {

    private final ProductRepository repo;
    @Autowired
    private ChatClient chatClient;

    @Autowired
    private PgVectorStore vectorStore;


    private RestTemplate restTemplate;

    @Autowired
    public ProdService(ProductRepository repo , RestTemplate restTemplate) {
        this.repo = repo;
        this.restTemplate = restTemplate;
    }


    public List<Product> getproducts() {
        return repo.findAll();
    }

    public Product getproductbyid(int id) {
        Optional<Product> isexist = repo.findById(id);
        return isexist.orElse(null);
    }

    public Product addproduct(Product product, MultipartFile imagefile) throws IOException {
        product.setImageData(imagefile.getBytes());
        product.setImageType(imagefile.getContentType());
        product.setImageName(imagefile.getName());


        String Description = product.getDescription();

//        String url = "http://127.0.0.1:8000/generate_tags";
//        Map<String ,String> body = new HashMap<>();
//        body.put("description",Description);
//
//        HttpHeaders headers= new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        HttpEntity<Map<String,String>> httpEntity = new HttpEntity<>(body,headers);
//        try{
//            ResponseEntity<Map> response = restTemplate.postForEntity(url,httpEntity,Map.class);
//            if(response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
//            {
//                String tags= (String) response.getBody().get("tags"); //
//                product.setTags(tags);
//            }
//        }
//        catch(Exception e ){
//            e.printStackTrace();
//        }

        Product savedProduct = repo.save(product);
        String content =
                String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
                savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getBrand(),
                savedProduct.getCategory(),
                savedProduct.getPrice(),
                savedProduct.getReleaseDate(),
                savedProduct.isProductAvailable(),
                savedProduct.getStockQuantity()
        );



        Document document = new Document(
                UUID.randomUUID().toString(), // Unique document ID
                content, // The product details
                Map.of("productId", String.valueOf(savedProduct.getId()))  // Mapped to product_id ?? What is use of productId when we already have document ID, how does it help ?
        );

        vectorStore.add(List.of(document)); // Adding document to vector store

        return savedProduct;
    }

    public Product update(int id, Product product, MultipartFile image) throws IOException {
        Optional<Product> pp = repo.findById(id);
        if(pp.isPresent())
        {
            product.setImageType(image.getContentType());
            product.setImageData(image.getBytes());
            String image_name  = image.getName();
            product.setImageName(image_name);


            String Description = product.getDescription();

//            String url = "http://127.0.0.1:8000/generate_tags";
//            Map<String ,String> body = new HashMap<>();
//            body.put("description",Description);
//
//            HttpHeaders headers= new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//
//            HttpEntity<Map<String,String>> httpEntity = new HttpEntity<>(body,headers);
//            try{
//                ResponseEntity<Map> response = restTemplate.postForEntity(url,httpEntity,Map.class);
//                if(response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
//                {
//                    String tags= (String) response.getBody().get("tags"); //
//                    product.setTags(tags);
//                }
//            }
//            catch(Exception e ){
//                e.printStackTrace();
//            }

            repo.save(product);
            return product;
        }
        return null;
    }

    public void delete_product(int id) {
        repo.deleteById(id);
    }

    public List<Product> search(String keyword) {
        return repo.search(keyword);
    }

    public String generateDescription(String name, String category) {
        String descPrompt = String.format("""
                
                Write a concise and professional product description for an e-commerce listing.
                
                Product Name: %s
                Category: %s
                
                Keep it simple, engaging, and highlight its primary features or benefits.
                Avoid technical jargon and keep it customer-friendly.
                Limit the description to 250 characters maximum.
                
                """, name , category );

        return chatClient.prompt(descPrompt)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();

    }
}