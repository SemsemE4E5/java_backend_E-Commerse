package com.ecommerce.controller;

import com.ecommerce.service.ReviewService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/reviews/*")
public class ReviewServlet extends HttpServlet {

    private static final Logger        logger        = LoggerFactory.getLogger(ReviewServlet.class);
    private final        ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // لازم يكون logged in
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        int    userId    = (int) session.getAttribute("userId");
        String productId = req.getParameter("productId");
        String rating    = req.getParameter("rating");
        String comment   = req.getParameter("comment");

        // Validation
        if (isBlank(productId) || isBlank(rating) || isBlank(comment)) {
            req.getSession().setAttribute("error", "كل الحقول مطلوبة");
            res.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        try {
            boolean added = reviewService.addReview(
                    userId,
                    Integer.parseInt(productId),
                    Integer.parseInt(rating),
                    comment
            );

            if (added) {
                logger.info("Review جديد من userId: {}", userId);
                req.getSession().setAttribute("success", "تم إضافة الريفيو");
            } else {
                req.getSession().setAttribute("error", "فشل إضافة الريفيو");
            }

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("error", "بيانات غير صحيحة");
        }

        res.sendRedirect(req.getContextPath() + "/home");
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}