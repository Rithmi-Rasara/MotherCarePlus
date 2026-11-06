package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.Article;
import com.nibm.mothercare.repository.ArticleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ArticleController {

    private final ArticleRepository articleRepository;

    public ArticleController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles() {
        return ResponseEntity.ok(articleRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Article> getArticleById(@PathVariable Integer id) {
        return articleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Article> createArticle(@RequestBody Article article) {
        if (article.getCreatedAt() == null || article.getCreatedAt().isEmpty()) {
            article.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        if (article.getAdminId() == null) {
            article.setAdminId(1);
        }
        return ResponseEntity.ok(articleRepository.save(article));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Article> updateArticle(@PathVariable Integer id, @RequestBody Article update) {
        return articleRepository.findById(id).map(existing -> {
            existing.setTitle(update.getTitle());
            existing.setContent(update.getContent());
            existing.setImageUrl(update.getImageUrl());
            return ResponseEntity.ok(articleRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteArticle(@PathVariable Integer id) {
        articleRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Article deleted"));
    }
}
