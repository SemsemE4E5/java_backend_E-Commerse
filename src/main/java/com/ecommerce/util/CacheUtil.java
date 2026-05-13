package com.ecommerce.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class CacheUtil {

    private static final Logger    logger = LoggerFactory.getLogger(CacheUtil.class);
    private static       JedisPool pool;

    static {
        try {
            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(10);
            pool = new JedisPool(config, "localhost", 6379);
            try (Jedis jedis = pool.getResource()) {
                jedis.ping();
                logger.info("Redis متصل ✅");
            }
        } catch (Exception e) {
            logger.error("Redis مش شغال ❌: {}", e.getMessage());
        }
    }

    private CacheUtil() {}

    public static String get(String key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.get(key);
        } catch (Exception e) {
            logger.warn("Cache get فشل: {}", e.getMessage());
            return null;
        }
    }

    public static void set(String key, String value, int seconds) {
        try (Jedis jedis = pool.getResource()) {
            jedis.setex(key, seconds, value);
        } catch (Exception e) {
            logger.warn("Cache set فشل: {}", e.getMessage());
        }
    }

    public static void delete(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(key);
        } catch (Exception e) {
            logger.warn("Cache delete فشل: {}", e.getMessage());
        }
    }

    public static boolean exists(String key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.exists(key);
        } catch (Exception e) {
            return false;
        }
    }
}