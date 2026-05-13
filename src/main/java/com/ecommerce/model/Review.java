package com.ecommerce.model;

public class Review {

    private int    id;
    private int    userId;
    private int    productId;
    private int    rating;
    private String comment;
    private String createdAt;

    // اسم المستخدم للعرض في الـ UI (مش موجود في الـ DB مباشرةً)
    private String username;

    public Review() {}

    public Review(int userId, int productId, int rating, String comment) {
        this.userId    = userId;
        this.productId = productId;
        this.rating    = rating;
        this.comment   = comment;
    }

    public int    getId()                  { return id; }
    public void   setId(int id)            { this.id = id; }

    public int    getUserId()              { return userId; }
    public void   setUserId(int u)         { this.userId = u; }

    public int    getProductId()           { return productId; }
    public void   setProductId(int p)      { this.productId = p; }

    public int    getRating()              { return rating; }
    public void   setRating(int r)         { this.rating = r; }

    public String getComment()             { return comment; }
    public void   setComment(String c)     { this.comment = c; }

    public String getCreatedAt()           { return createdAt; }
    public void   setCreatedAt(String c)   { this.createdAt = c; }

    public String getUsername()            { return username; }
    public void   setUsername(String u)    { this.username = u; }
}