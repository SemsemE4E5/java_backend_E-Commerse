<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.ecommerce.model.User" %>
<%@ page import="com.ecommerce.model.Product" %>
<%@ page import="com.ecommerce.model.Review" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>المتجر</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background: #f5f5f5; }

        /* Navbar */
        .navbar {
            background: #2c3e50; color: white;
            padding: 1rem 2rem;
            display: flex; justify-content: space-between; align-items: center;
        }
        .navbar a { color: white; text-decoration: none; margin-left: 1rem; }
        .navbar a:hover { text-decoration: underline; }

        /* Messages */
        .success { background: #d4edda; color: #155724; padding: 1rem; margin: 1rem 2rem; border-radius: 5px; }
        .error   { background: #f8d7da; color: #721c24; padding: 1rem; margin: 1rem 2rem; border-radius: 5px; }

        /* Products */
        .section { padding: 2rem; }
        .section h2 { margin-bottom: 1rem; color: #2c3e50; }
        .products-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
            gap: 1rem;
        }
        .product-card {
            background: white; border-radius: 8px;
            padding: 1rem; box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        .product-card h3 { color: #2c3e50; margin-bottom: 0.5rem; }
        .product-card .price { color: #27ae60; font-weight: bold; font-size: 1.2rem; }
        .product-card .stock { color: #7f8c8d; font-size: 0.9rem; }
        .product-card a { display: inline-block; margin-top: 0.5rem; color: #3498db; text-decoration: none; }

        /* Admin delete button */
        .btn-delete {
            background: #e74c3c; color: white;
            border: none; padding: 0.4rem 0.8rem;
            border-radius: 4px; cursor: pointer;
            margin-top: 0.5rem;
        }

        /* Add Product Form */
        .add-product-form {
            background: white; padding: 1.5rem;
            border-radius: 8px; margin-bottom: 1.5rem;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        .add-product-form input {
            padding: 0.5rem; margin: 0.3rem;
            border: 1px solid #ddd; border-radius: 4px;
            width: 180px;
        }
        .btn-add {
            background: #27ae60; color: white;
            border: none; padding: 0.5rem 1rem;
            border-radius: 4px; cursor: pointer;
        }

        /* Reviews */
        .review-card {
            background: white; border-radius: 8px;
            padding: 1rem; margin-bottom: 1rem;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        .review-card .stars { color: #f39c12; }
        .review-card .author { color: #7f8c8d; font-size: 0.9rem; }

        /* Add Review Form */
        .add-review-form {
            background: white; padding: 1.5rem;
            border-radius: 8px; margin-bottom: 1.5rem;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        .add-review-form select,
        .add-review-form textarea {
            padding: 0.5rem; margin: 0.3rem;
            border: 1px solid #ddd; border-radius: 4px;
            width: 100%;
        }
        .btn-submit {
            background: #3498db; color: white;
            border: none; padding: 0.5rem 1rem;
            border-radius: 4px; cursor: pointer;
            margin-top: 0.5rem;
        }
    </style>
</head>
<body>

<%
    User    loggedUser = (User)    request.getAttribute("loggedUser");
    List<Product> products = (List<Product>) request.getAttribute("products");
    List<Review>  reviews  = (List<Review>)  request.getAttribute("reviews");
    String success = (String) session.getAttribute("success");
    String error   = (String) session.getAttribute("error");
    session.removeAttribute("success");
    session.removeAttribute("error");
%>

<!-- Navbar -->
<div class="navbar">
    <span>🛒 المتجر</span>
    <div>
        <% if (loggedUser != null) { %>
        <span>أهلاً، <%= loggedUser.getUsername() %></span>
        <a href="${pageContext.request.contextPath}/user/signout">خروج</a>
        <a href="#" onclick="deleteAccount()">حذف حسابي</a>
        <% } else { %>
        <a href="${pageContext.request.contextPath}/login.jsp">دخول</a>
        <a href="${pageContext.request.contextPath}/signup.jsp">تسجيل</a>
        <% } %>
    </div>
</div>

<!-- Messages -->
<% if (success != null) { %><div class="success"><%= success %></div><% } %>
<% if (error   != null) { %><div class="error"><%= error %></div><% } %>

<!-- Products Section -->
<div class="section">
    <h2>المنتجات</h2>

    <!-- Add Product — Admin فقط -->
    <% if (loggedUser != null && "admin".equals(loggedUser.getRole())) { %>
    <div class="add-product-form">
        <h3>إضافة منتج جديد</h3>
        <form action="${pageContext.request.contextPath}/products" method="post">
            <input type="text"   name="name"        placeholder="اسم المنتج"  required />
            <input type="text"   name="description" placeholder="الوصف" />
            <input type="number" name="price"       placeholder="السعر" step="0.01" required />
            <input type="number" name="stock"       placeholder="الكمية" />
            <button type="submit" class="btn-add">إضافة</button>
        </form>
    </div>
    <% } %>

    <!-- Products Grid -->
    <div class="products-grid">
        <% if (products != null) {
            for (Product p : products) { %>
        <div class="product-card">
            <h3><%= p.getName() %></h3>
            <p><%= p.getDescription() != null ? p.getDescription() : "" %></p>
            <p class="price"><%= p.getPrice() %> ج.م</p>
            <p class="stock">المخزون: <%= p.getStock() %></p>
            <a href="${pageContext.request.contextPath}/products/<%= p.getId() %>">التفاصيل</a>

            <!-- Delete — Admin فقط -->
            <% if (loggedUser != null && "admin".equals(loggedUser.getRole())) { %>
            <button class="btn-delete" onclick="deleteProduct(<%= p.getId() %>)">حذف</button>
            <% } %>
        </div>
        <% } } %>
    </div>
</div>

<!-- Reviews Section -->
<div class="section">
    <h2>الريفيوز</h2>

    <!-- Add Review — Logged In فقط -->
    <% if (loggedUser != null) { %>
    <div class="add-review-form">
        <h3>أضف ريفيو</h3>
        <form action="${pageContext.request.contextPath}/reviews/add" method="post">
            <select name="productId" required>
                <option value="">اختر منتج</option>
                <% if (products != null) {
                    for (Product p : products) { %>
                <option value="<%= p.getId() %>"><%= p.getName() %></option>
                <% } } %>
            </select>
            <select name="rating" required>
                <option value="">التقييم</option>
                <option value="5">⭐⭐⭐⭐⭐ ممتاز</option>
                <option value="4">⭐⭐⭐⭐ جيد جداً</option>
                <option value="3">⭐⭐⭐ جيد</option>
                <option value="2">⭐⭐ مقبول</option>
                <option value="1">⭐ ضعيف</option>
            </select>
            <textarea name="comment" rows="3" placeholder="اكتب تعليقك..." required></textarea>
            <button type="submit" class="btn-submit">إرسال</button>
        </form>
    </div>
    <% } %>

    <!-- Reviews List -->
    <% if (reviews != null) {
        for (Review r : reviews) { %>
    <div class="review-card">
        <div class="stars">
            <% for (int i = 0; i < r.getRating(); i++) { %>⭐<% } %>
        </div>
        <p><%= r.getComment() %></p>
        <p class="author">— <%= r.getUsername() %> | <%= r.getCreatedAt() %></p>
    </div>
    <% } } %>
</div>

<script>
    function deleteProduct(id) {
        if (!confirm("متأكد من حذف المنتج؟")) return;
        fetch('${pageContext.request.contextPath}/products/' + id, {
            method: 'DELETE'
        }).then(res => {
            if (res.ok) location.reload();
            else alert("فشل الحذف");
        });
    }

    function deleteAccount() {
        if (!confirm("متأكد من حذف حسابك؟ العملية مش قابلة للتراجع")) return;
        fetch('${pageContext.request.contextPath}/user/delete', {
            method: 'DELETE'
        }).then(res => {
            if (res.ok) location.href = '${pageContext.request.contextPath}/signup.jsp';
        });
    }
</script>

</body>
</html>