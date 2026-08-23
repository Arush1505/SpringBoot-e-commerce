package com.arush.ecommerce_new.Model;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.autoconfigure.web.WebProperties;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String description;
    private String brand;
    private Float price;
    private String category;


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yy") // It  won't change the Date data type , it will  be formatted when serializing to JSON and vice versa
    private Date releaseDate;
    private boolean productAvailable;
    private int stockQuantity;

    private String ImageName;
    private String ImageType;
    @Lob
    @Basic(fetch = FetchType.EAGER)
    private byte[] ImageData;
    public byte[] getImageData() {
        return ImageData;
    }

    public void setImageData(byte[] imageData) {
        ImageData = imageData;
    }

    public String getImageName() {
        return ImageName;
    }

    public void setImageName(String imageName) {
        ImageName = imageName;
    }

    public String getImageType() {
        return ImageType;
    }

    public void setImageType(String imageType) {
        ImageType = imageType;
    }
}
