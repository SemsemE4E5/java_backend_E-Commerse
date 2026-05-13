package com.ecommerce.filter;

import com.ecommerce.util.CacheUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebFilter(urlPatterns = {"/*"})
public class RateLimitFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);

    // الحد الأقصى للطلبات
    private static final int    MAX_REQUESTS = 100;
    private static final int    WINDOW_SEC   = 60;  // في دقيقة واحدة

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req = (HttpServletRequest)  request;
        HttpServletResponse res = (HttpServletResponse) response;

        // جيب الـ IP بتاع المستخدم
        String ip  = getClientIp(req);
        String key = "rate:" + ip;

        try {
            String current = CacheUtil.get(key);

            if (current == null) {
                // أول طلب — ابدأ العد
                CacheUtil.set(key, "1", WINDOW_SEC);

            } else {
                int count = Integer.parseInt(current);

                if (count >= MAX_REQUESTS) {
                    // تجاوز الحد
                    logger.warn("Rate limit وصل للحد: IP={}, count={}", ip, count);
                    res.setStatus(429);
                    res.setContentType("application/json");
                    res.getWriter().write(
                            "{\"error\": \"Too many requests. Please wait a minute.\"}"
                    );
                    return;
                }

                // زوّد العداد
                CacheUtil.set(key, String.valueOf(count + 1), WINDOW_SEC);
            }

        } catch (Exception e) {
            // لو Redis وقع — اسمح بالطلب عشان مميزش الـ app
            logger.warn("RateLimitFilter error: {}", e.getMessage());
        }

        chain.doFilter(request, response);
    }

    // جيب الـ IP الحقيقي حتى لو في Proxy
    private String getClientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = req.getRemoteAddr();
        }
        return ip;
    }
}