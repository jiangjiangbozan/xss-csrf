package com.example.backend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class BackendApplication {
    private final AtomicLong idGen = new AtomicLong(1);
    private final List<Comment> comments = Collections.synchronizedList(new ArrayList<>());

    @PostMapping("/comments")
    public Map<String, Object> createComment(@RequestParam String username,
                                             @RequestParam String content,
                                             HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("user") == null) {
            return Map.of("error", "not authenticated");
        }
        long id = idGen.getAndIncrement();
        comments.add(new Comment(id, username, content, System.currentTimeMillis()));
        return Map.of("id", id, "ok", true);
    }

    public record Comment(long id, String username, String content, long ts) {
    }

    @GetMapping("/comments")
    public List<Comment> listComments() {
        return new ArrayList<>(comments);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, HttpServletRequest req) {
        HttpSession session = req.getSession(true);
        session.setAttribute("user", username);
        return Map.of("message", "ok", "user", username);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        return Map.of("message", "logged out");
    }

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
