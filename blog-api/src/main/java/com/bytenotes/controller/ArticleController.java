package com.bytenotes.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bytenotes.common.Result;
import com.bytenotes.entity.Article;
import com.bytenotes.service.ArticleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public Result<?> listArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String keyword) {
        Page<Article> result = articleService.listArticles(page, size, category, tagId, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getArticle(@PathVariable Long id) {
        Article article = articleService.getArticleDetail(id);
        if (article == null) {
            return Result.error(404, "Article not found");
        }
        return Result.success(article);
    }

    @PostMapping
    public Result<?> createArticle(@RequestBody Map<String, Object> body) {
        Article article = new Article();
        article.setTitle((String) body.get("title"));
        article.setContent((String) body.get("content"));
        article.setSummary((String) body.get("summary"));
        article.setCategory((String) body.get("category"));
        article.setCoverImage((String) body.get("coverImage"));
        article.setStatus(body.get("status") != null ? (Integer) body.get("status") : 0);
        @SuppressWarnings("unchecked")
        List<Long> tagIds = body.get("tagIds") != null ?
            ((List<Number>) body.get("tagIds")).stream().map(Number::longValue).toList() : null;
        articleService.createArticle(article, tagIds);
        return Result.success(article);
    }

    @PutMapping("/{id}")
    public Result<?> updateArticle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Article article = articleService.getById(id);
        if (article == null) {
            return Result.error(404, "Article not found");
        }
        if (body.get("title") != null) article.setTitle((String) body.get("title"));
        if (body.get("content") != null) article.setContent((String) body.get("content"));
        if (body.get("summary") != null) article.setSummary((String) body.get("summary"));
        if (body.get("category") != null) article.setCategory((String) body.get("category"));
        if (body.get("coverImage") != null) article.setCoverImage((String) body.get("coverImage"));
        if (body.get("status") != null) article.setStatus((Integer) body.get("status"));
        @SuppressWarnings("unchecked")
        List<Long> tagIds = body.get("tagIds") != null ?
            ((List<Number>) body.get("tagIds")).stream().map(Number::longValue).toList() : null;
        articleService.updateArticle(article, tagIds);
        return Result.success(article);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }
}
