package com.ecommerce.model;

public class Product {

    private int    id;
    private String name;
    private String description;
    private double price;
    private int    stock;
    private String createdAt;

    public Product() {}

    public Product(String name, String description, double price, int stock) {
        this.name        = name;
        this.description = description;
        this.price       = price;
        this.stock       = stock;
    }

    public int    getId()                   { return id; }
    public void   setId(int id)             { this.id = id; }

    public String getName()                 { return name; }
    public void   setName(String n)         { this.name = n; }

    public String getDescription()          { return description; }
    public void   setDescription(String d)  { this.description = d; }

    public double getPrice()                { return price; }
    public void   setPrice(double p)        { this.price = p; }

    public int    getStock()                { return stock; }
    public void   setStock(int s)           { this.stock = s; }

    public String getCreatedAt()            { return createdAt; }
    public void   setCreatedAt(String c)    { this.createdAt = c; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + "}";
    }
}