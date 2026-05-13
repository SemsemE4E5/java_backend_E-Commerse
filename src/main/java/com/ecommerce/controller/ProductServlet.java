package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/products/*")
public class ProductServlet extends HttpServlet {

    private static final Logger         logger         = LoggerFactory.getLogger(ProductServlet.class);
    private final        ProductService productService = new ProductService();

    // عرض تفاصيل منتج واحد
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if (path != null && path.length() > 1) {
            try {
                int     id      = Integer.parseInt(path.substring(1));
                Product product = productService.getProductById(id);

                if (product == null) {
                    res.sendError(404, "المنتج مش موجود");
                    return;
                }

                req.setAttribute("product", product);
                req.getRequestDispatcher("/product-details.jsp").forward(req, res);

            } catch (NumberFormatException e) {
                res.sendError(400, "ID غير صحيح");
            }
        } else {
            res.sendRedirect(req.getContextPath() + "/home");
        }
    }

    // إضافة منتج — Admin فقط
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // تأكد إن المستخدم Admin
        HttpSession session = req.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            res.sendError(403, "ممنوع — Admins فقط");
            return;
        }

        String name        = req.getParameter("name");
        String description = req.getParameter("description");
        String priceStr    = req.getParameter("price");
        String stockStr    = req.getParameter("stock");

        // Validation
        if (isBlank(name) || isBlank(priceStr)) {
            req.getSession().setAttribute("error", "الاسم والسعر مطلوبين");
            res.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int    stock = stockStr != null ? Integer.parseInt(stockStr) : 0;

            boolean added = productService.addProduct(name, description, price, stock);

            if (added) {
                logger.info("منتج جديد اتضاف: {}", name);
                req.getSession().setAttribute("success", "تم إضافة المنتج");
            } else {
                req.getSession().setAttribute("error", "فشل إضافة المنتج");
            }

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("error", "السعر أو الكمية غير صحيحة");
        }

        res.sendRedirect(req.getContextPath() + "/home");
    }

    // حذف منتج — Admin فقط
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            res.sendError(403, "ممنوع — Admins فقط");
            return;
        }

        String path = req.getPathInfo();
        if (path == null || path.length() <= 1) {
            res.sendError(400, "ID مطلوب");
            return;
        }

        try {
            int     id      = Integer.parseInt(path.substring(1));
            boolean deleted = productService.deleteProduct(id);

            res.setContentType("application/json");
            if (deleted) {
                res.getWriter().write("{\"success\": true}");
            } else {
                res.setStatus(404);
                res.getWriter().write("{\"error\": \"المنتج مش موجود\"}");
            }

        } catch (NumberFormatException e) {
            res.sendError(400, "ID غير صحيح");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}