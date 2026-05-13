package com.ecommerce.filter;

import com.ecommerce.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter(urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    // الصفحات دي مش محتاجة login
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/login.jsp",
            "/signup.jsp",
            "/user/signin",
            "/user/signup",
            "/home",
            "/index.jsp",
            "/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse res  = (HttpServletResponse) response;

        String path = req.getServletPath();

        // لو الـ path public — اسمح بالطلب من غير تحقق
        for (String pub : PUBLIC_PATHS) {
            if (path.equals(pub) || path.startsWith(pub)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // لو static resource — اسمح
        if (path.endsWith(".css") || path.endsWith(".js") ||
                path.endsWith(".png") || path.endsWith(".jpg")) {
            chain.doFilter(request, response);
            return;
        }

        // شيك على الـ Session
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            chain.doFilter(request, response);
            return;
        }

        // شيك على الـ JWT
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (JwtUtil.isValid(token)) {
                req.setAttribute("userId", JwtUtil.getUserId(token));
                req.setAttribute("role",   JwtUtil.getRole(token));
                chain.doFilter(request, response);
                return;
            }
        }

        // مش مصرح — روح للـ login
        res.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}