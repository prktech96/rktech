package salary.portal.app.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/cache")
@RequiredArgsConstructor
@Slf4j
public class CacheController {

    private final RedisTemplate<String, Object> redisTemplate;

    @GetMapping
    public String cacheManagement(Model model) {
        return "cache-management";
    }

    @GetMapping("/keys")
    @ResponseBody
    public Map<String, Object> getCacheKeys(@RequestParam(defaultValue = "*") String pattern) {
        Map<String, Object> response = new HashMap<>();
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            List<Map<String, Object>> keyDetails = new ArrayList<>();
            
            for (String key : keys) {
                Map<String, Object> keyInfo = new HashMap<>();
                keyInfo.put("key", key);
                keyInfo.put("type", redisTemplate.type(key).code());
                keyInfo.put("ttl", redisTemplate.getExpire(key, TimeUnit.SECONDS));
                keyInfo.put("size", getKeySize(key));
                keyDetails.add(keyInfo);
            }
            
            response.put("success", true);
            response.put("keys", keyDetails);
            response.put("total", keys.size());
        } catch (Exception e) {
            log.error("Error getting cache keys", e);
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @GetMapping("/value")
    @ResponseBody
    public Map<String, Object> getCacheValue(@RequestParam String key) {
        Map<String, Object> response = new HashMap<>();
        try {
            Object value = redisTemplate.opsForValue().get(key);
            response.put("success", true);
            response.put("value", value);
            response.put("type", "string");
            
            // Try to get additional info if it's a hash
            if (redisTemplate.type(key).code() == "hash") {
                response.put("hashData", redisTemplate.opsForHash().entries(key));
                response.put("type", "hash");
            }
        } catch (Exception e) {
            log.error("Error getting cache value for key: {}", key, e);
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/key")
    @ResponseBody
    public Map<String, Object> deleteCacheKey(@RequestParam String key) {
        Map<String, Object> response = new HashMap<>();
        try {
            Boolean deleted = redisTemplate.delete(key);
            response.put("success", true);
            response.put("deleted", deleted);
        } catch (Exception e) {
            log.error("Error deleting cache key: {}", key, e);
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/clear")
    @ResponseBody
    public Map<String, Object> clearCache(@RequestParam(defaultValue = "*") String pattern) {
        Map<String, Object> response = new HashMap<>();
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            long deletedCount = 0;
            if (keys != null && !keys.isEmpty()) {
                deletedCount = redisTemplate.delete(keys);
            }
            response.put("success", true);
            response.put("deletedCount", deletedCount);
        } catch (Exception e) {
            log.error("Error clearing cache with pattern: {}", pattern, e);
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @GetMapping("/stats")
    @ResponseBody
    public Map<String, Object> getCacheStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            Properties info = redisTemplate.getConnectionFactory().getConnection().info();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("redis_version", info.get("redis_version"));
            stats.put("used_memory", info.get("used_memory_human"));
            stats.put("used_memory_peak", info.get("used_memory_peak_human"));
            stats.put("connected_clients", info.get("connected_clients"));
            stats.put("total_commands_processed", info.get("total_commands_processed"));
            stats.put("keyspace_hits", info.get("keyspace_hits"));
            stats.put("keyspace_misses", info.get("keyspace_misses"));
            stats.put("expired_keys", info.get("expired_keys"));
            stats.put("evicted_keys", info.get("evicted_keys"));
            
            // Calculate hit rate
            long hits = Long.parseLong(info.get("keyspace_hits").toString());
            long misses = Long.parseLong(info.get("keyspace_misses").toString());
            double hitRate = (hits + misses) > 0 ? (double) hits / (hits + misses) * 100 : 0;
            stats.put("hit_rate", String.format("%.2f%%", hitRate));
            
            response.put("success", true);
            response.put("stats", stats);
        } catch (Exception e) {
            log.error("Error getting cache stats", e);
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    private int getKeySize(String key) {
        try {
            String type = redisTemplate.type(key).code();
            switch (type) {
                case "string":
                    Object value = redisTemplate.opsForValue().get(key);
                    return value != null ? value.toString().length() : 0;
                case "hash":
                    return redisTemplate.opsForHash().size(key).intValue();
                case "list":
                    return redisTemplate.opsForList().size(key).intValue();
                case "set":
                    return redisTemplate.opsForSet().size(key).intValue();
                case "zset":
                    return redisTemplate.opsForZSet().size(key).intValue();
                default:
                    return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }
}
