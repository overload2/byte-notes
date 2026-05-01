package com.bytenotes.controller;

import com.bytenotes.common.Result;
import com.bytenotes.service.ArticleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final ArticleService articleService;

    public CategoryController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public Result<?> listCategories() {
        return Result.success(articleService.listCategories());
    }
}
