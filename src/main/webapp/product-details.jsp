<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.ecommerce.model.Product" %>
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <title>تفاصيل المنتج</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background: #f5f5f5; padding: 2rem; }
        .card {
            background: white; max-width: 600px;
            margin: 0 auto; padding: 2rem;
            border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        h2 { color: #2c3e50; margin-bottom: 1rem; }
        .price { color: #27ae60; font-size: 1.5rem; font-weight: bold; margin: 1rem 0; }
        .stock { color: #7f8c8d; margin-bottom: 1rem; }
        .back  { color: #3498db; text-decoration: none; }
    </style>
</head>
<body>
<%  Product product = (Product) request.getAttribute("product"); %>
<div class="card">
    <% if (product != null) { %>
    <h2><%= product.getName() %></h2>
    <p><%= product.getDescription() != null ? product.getDescription() : "لا يوجد وصف" %></p>
    <p class="price"><%= product.getPrice() %> ج.م</p>
    <p class="stock">المخزون: <%= product.getStock() %> قطعة</p>
    <p style="color:#7f8c8d; font-size:0.9rem;">أضيف في: <%= product.getCreatedAt() %></p>
    <% } else { %>
    <p>المنتج مش موجود</p>
    <% } %>
    <br>
    <a href="${pageContext.request.contextPath}/home" class="back">← رجوع للرئيسية</a>
</div>
</body>
</html>