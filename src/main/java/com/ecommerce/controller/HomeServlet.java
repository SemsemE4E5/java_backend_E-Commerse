package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.model.Review;
import com.ecommerce.model.User;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.ReviewService;
import com.ecommerce.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final Logger         logger         = LoggerFactory.getLogger(HomeServlet.class);
    private final        ProductService productService = new ProductService();
    private final        ReviewService  reviewService  = new ReviewService();
    private final        UserService    userService    = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // جيب المنتجات والريفيوز
        List<Product> products = productService.getAllProducts();
        List<Review>  reviews  = reviewService.getAllReviews();

        // جيب بيانات المستخدم اللي داخل لو موجود
        User loggedUser = null;
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            int userId = (int) session.getAttribute("userId");
            loggedUser = userService.getUserById(userId);
        }

        // ابعت البيانات للـ JSP
        req.setAttribute("products",   products);
        req.setAttribute("reviews",    reviews);
        req.setAttribute("loggedUser", loggedUser);

        logger.info("Home page loaded — {} products, {} reviews",
                products.size(), reviews.size());

        req.getRequestDispatcher("/index.jsp").forward(req, res);
    }
}