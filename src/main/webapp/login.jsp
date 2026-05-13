<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <title>تسجيل الدخول</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            display: flex; justify-content: center; align-items: center;
            min-height: 100vh;
        }
        .card {
            background: white; padding: 2rem;
            border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            width: 350px;
        }
        h2 { text-align: center; color: #2c3e50; margin-bottom: 1.5rem; }
        input {
            width: 100%; padding: 0.7rem;
            margin-bottom: 1rem;
            border: 1px solid #ddd; border-radius: 4px;
            font-size: 1rem;
        }
        button {
            width: 100%; padding: 0.8rem;
            background: #2c3e50; color: white;
            border: none; border-radius: 4px;
            font-size: 1rem; cursor: pointer;
        }
        button:hover { background: #34495e; }
        .error   { background: #f8d7da; color: #721c24; padding: 0.7rem; border-radius: 4px; margin-bottom: 1rem; }
        .success { background: #d4edda; color: #155724; padding: 0.7rem; border-radius: 4px; margin-bottom: 1rem; }
        .link { text-align: center; margin-top: 1rem; }
        .link a { color: #3498db; }
    </style>
</head>
<body>
<%
    String error   = (String) session.getAttribute("error");
    String success = (String) session.getAttribute("success");
    session.removeAttribute("error");
    session.removeAttribute("success");
%>
<div class="card">
    <h2>تسجيل الدخول</h2>
    <% if (error   != null) { %><div class="error"><%= error %></div><% } %>
    <% if (success != null) { %><div class="success"><%= success %></div><% } %>
    <form action="${pageContext.request.contextPath}/user/signin" method="post">
        <input type="email"    name="email"    placeholder="البريد الإلكتروني" required />
        <input type="password" name="password" placeholder="كلمة المرور"       required />
        <button type="submit">دخول</button>
    </form>
    <div class="link">
        <a href="${pageContext.request.contextPath}/signup.jsp">مش عندك حساب؟ سجّل دلوقتي</a>
    </div>
</div>
</body>
</html>