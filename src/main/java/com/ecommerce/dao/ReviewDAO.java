package com.ecommerce.dao;

import com.ecommerce.model.Review;
import com.ecommerce.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    private static final Logger logger = LoggerFactory.getLogger(ReviewDAO.class);

    // إضافة review جديد
    public boolean addReview(Review review) {
        String sql = "INSERT INTO reviews (user_id, product_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, review.getUserId());
            stmt.setInt(2, review.getProductId());
            stmt.setInt(3, review.getRating());
            stmt.setString(4, review.getComment());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("خطأ في addReview: {}", e.getMessage());
            return false;
        }
    }

    // جلب كل الـ reviews (للـ Home Page)
    public List<Review> getAllReviews() {
        List<Review> reviews = new ArrayList<>();
        // JOIN عشان نجيب اسم المستخدم مع الـ review
        String sql = """
                SELECT r.*, u.username
                FROM reviews r
                JOIN users u ON r.user_id = u.id
                ORDER BY r.created_at DESC
                """;

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reviews.add(mapRow(rs));
            }

        } catch (SQLException e) {
            logger.error("خطأ في getAllReviews: {}", e.getMessage());
        }
        return reviews;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setProductId(rs.getInt("product_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getString("created_at"));
        // من الـ JOIN
        try { r.setUsername(rs.getString("username")); }
        catch (SQLException ignored) {}
        return r;
    }
}