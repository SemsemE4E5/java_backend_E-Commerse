package com.ecommerce.service;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Product;
import com.ecommerce.util.CacheUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ProductService {

    private static final Logger     logger     = LoggerFactory.getLogger(ProductService.class);
    private final        ProductDAO productDAO = new ProductDAO();
    private final        Gson       gson       = new Gson();

    private static final String CACHE_KEY = "all_products";

    // جلب كل المنتجات — بيشيك على Redis الأول
    public List<Product> getAllProducts() {

        // 1. شيك على الـ Cache
        String cached = CacheUtil.get(CACHE_KEY);
        if (cached != null) {
            logger.info("المنتجات من الـ Cache");
            return gson.fromJson(cached, new TypeToken<List<Product>>(){}.getType());
        }

        // 2. لو مش موجود — جيب من الـ DB
        logger.info("المنتجات من الـ Database");
        List<Product> products = productDAO.getAllProducts();

        // 3. احفظ في الـ Cache لمدة 10 دقايق
        CacheUtil.set(CACHE_KEY, gson.toJson(products), 600);

        return products;
    }

    // جلب منتج واحد
    public Product getProductById(int id) {
        return productDAO.getProductById(id);
    }

    // إضافة منتج — وبعدين امسح الـ Cache
    public boolean addProduct(String name, String description, double price, int stock) {

        if (name == null || name.isBlank() || price <= 0) {
            logger.warn("بيانات المنتج غير صحيحة");
            return false;
        }

        Product product = new Product(name, description, price, stock);
        boolean added = productDAO.addProduct(product);

        if (added) {
            CacheUtil.delete(CACHE_KEY); // امسح الـ Cache عشان يتحدث
            logger.info("منتج جديد: {}", name);
        }
        return added;
    }

    // حذف منتج
    public boolean deleteProduct(int id) {
        boolean deleted = productDAO.deleteProduct(id);
        if (deleted) {
            CacheUtil.delete(CACHE_KEY);
            logger.info("تم حذف المنتج id: {}", id);
        }
        return deleted;
    }
}