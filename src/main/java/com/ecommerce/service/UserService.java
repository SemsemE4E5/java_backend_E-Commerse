package com.ecommerce.service;

import com.ecommerce.dao.UserDAO;
import com.ecommerce.model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserService {

    private static final Logger  logger  = LoggerFactory.getLogger(UserService.class);
    private final        UserDAO userDAO = new UserDAO();

    // تسجيل مستخدم جديد
    public boolean signUp(String username, String email, String password) {

        // التحقق من المدخلات
        if (username == null || username.isBlank() ||
                email    == null || email.isBlank()    ||
                password == null || password.length() < 6) {
            logger.warn("بيانات Sign Up غير مكتملة");
            return false;
        }

        // تشفير الـ password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User(username, email, hashedPassword, "user");
        boolean created = userDAO.createUser(user);

        if (created) {
            logger.info("مستخدم جديد: {}", email);
        }
        return created;
    }

    // تسجيل الدخول — بيرجع User لو صح أو null لو غلط
    public User signIn(String email, String password) {

        if (email == null || password == null) return null;

        User user = userDAO.getUserByEmail(email);

        if (user == null) {
            logger.warn("محاولة دخول بـ email غير موجود: {}", email);
            return null;
        }

        // مقارنة الـ password مع الـ hash
        if (!BCrypt.checkpw(password, user.getPassword())) {
            logger.warn("كلمة مرور خاطئة للـ email: {}", email);
            return null;
        }

        logger.info("دخول ناجح: {}", email);
        return user;
    }

    // حذف الحساب
    public boolean deleteAccount(int userId) {
        boolean deleted = userDAO.deleteUser(userId);
        if (deleted) {
            logger.info("تم حذف المستخدم id: {}", userId);
        }
        return deleted;
    }

    // جلب مستخدم بالـ id
    public User getUserById(int id) {
        return userDAO.getUserById(id);
    }
}