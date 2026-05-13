package com.ecommerce.controller;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;
import com.ecommerce.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/user/*")
public class UserServlet extends HttpServlet {

    private static final Logger      logger      = LoggerFactory.getLogger(UserServlet.class);
    private final        UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String path = req.getPathInfo(); // /signup أو /signin

        switch (path) {
            case "/signup" -> handleSignUp(req, res);
            case "/signin" -> handleSignIn(req, res);
            default        -> res.sendError(404, "Not found");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if ("/delete".equals(path)) {
            handleDeleteAccount(req, res);
        } else {
            res.sendError(404, "Not found");
        }
    }

    // ── Sign Up ──────────────────────────────────────────
    private void handleSignUp(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String username = req.getParameter("username");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        // Validation
        if (isBlank(username) || isBlank(email) || isBlank(password)) {
            req.getSession().setAttribute("error", "كل الحقول مطلوبة");
            res.sendRedirect(req.getContextPath() + "/signup.jsp");
            return;
        }

        if (password.length() < 6) {
            req.getSession().setAttribute("error", "كلمة المرور أقل من 6 حروف");
            res.sendRedirect(req.getContextPath() + "/signup.jsp");
            return;
        }

        boolean created = userService.signUp(username, email, password);

        if (created) {
            req.getSession().setAttribute("success", "تم إنشاء الحساب — سجّل دخولك");
            res.sendRedirect(req.getContextPath() + "/login.jsp");
        } else {
            req.getSession().setAttribute("error", "الـ Email مستخدم بالفعل");
            res.sendRedirect(req.getContextPath() + "/signup.jsp");
        }
    }

    // ── Sign In ──────────────────────────────────────────
    private void handleSignIn(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (isBlank(email) || isBlank(password)) {
            req.getSession().setAttribute("error", "ادخل الـ Email والـ Password");
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        User user = userService.signIn(email, password);

        if (user == null) {
            req.getSession().setAttribute("error", "بيانات غلط");
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // Session (stateful)
        HttpSession session = req.getSession(true);
        session.setAttribute("userId",   user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role",     user.getRole());
        session.setMaxInactiveInterval(60 * 60); // ساعة

        // JWT (stateless) — نحطه في Cookie
        String token = JwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        Cookie jwtCookie = new Cookie("jwt", token);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setMaxAge(60 * 60 * 24); // يوم
        jwtCookie.setPath("/");
        res.addCookie(jwtCookie);

        logger.info("Sign In ناجح: {}", email);
        res.sendRedirect(req.getContextPath() + "/home");
    }

    // ── Delete Account ───────────────────────────────────
    private void handleDeleteAccount(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            res.sendError(401, "Unauthorized");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        boolean deleted = userService.deleteAccount(userId);

        if (deleted) {
            // امسح الـ Session والـ Cookie
            session.invalidate();
            Cookie jwtCookie = new Cookie("jwt", "");
            jwtCookie.setMaxAge(0);
            jwtCookie.setPath("/");
            res.addCookie(jwtCookie);

            logger.info("تم حذف الحساب id: {}", userId);
            res.sendRedirect(req.getContextPath() + "/signup.jsp");
        } else {
            res.sendError(500, "فشل حذف الحساب");
        }
    }

    // Sign Out
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if ("/signout".equals(req.getPathInfo())) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();

            Cookie jwtCookie = new Cookie("jwt", "");
            jwtCookie.setMaxAge(0);
            jwtCookie.setPath("/");
            res.addCookie(jwtCookie);

            res.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}