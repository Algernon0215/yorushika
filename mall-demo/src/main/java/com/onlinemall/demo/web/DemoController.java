package com.onlinemall.demo.web;

import com.onlinemall.common.api.R;
import com.onlinemall.demo.mapper.PingMapper;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST 控制器，对外暴露 mall-demo 相关 HTTP API（经网关路由）。
 * <p>所属模块：演示聚合：静态商城页、Feign 调用、搜索降级兜底。
 */
@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final StringRedisTemplate stringRedisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final PingMapper pingMapper;

    @GetMapping("/ping")
    /**
     * 业务方法：ping。
     */
    public R<Map<String, Object>> ping() {
        Map<String, Object> data = new HashMap<>();
        data.put("service", "mall-demo");
        data.put("time", Instant.now().toString());
        return R.ok(data);
    }

    /**
     * HTTP GET 接口：redis。
     */
    @GetMapping("/redis")
    /**
     * 业务方法：redis。
     */
    public R<Map<String, String>> redis() {
        String key = "mall-demo:ping";
        stringRedisTemplate.opsForValue().set(key, "ok");
        String value = stringRedisTemplate.opsForValue().get(key);
        Map<String, String> data = new HashMap<>();
        data.put("key", key);
        data.put("value", value);
        return R.ok(data);
    }

    /**
     * HTTP GET 接口：mysql。
     */
    @GetMapping("/mysql")
    /**
     * 业务方法：mysql。
     */
    public R<Integer> mysql() {
        return R.ok(pingMapper.pingDb());
    }

    /** 创建并关闭一条连接，用于校验 RabbitMQ broker 是否可达。 */
    @GetMapping("/rabbitmq")
    /**
     * 业务方法：rabbitmq。
     */
    public R<String> rabbitmq() {
        var conn = rabbitTemplate.getConnectionFactory().createConnection();
        try {
            return R.ok(Boolean.TRUE.equals(conn.isOpen()) ? "broker reachable" : "closed");
        } finally {
            conn.close();
        }
    }
}
