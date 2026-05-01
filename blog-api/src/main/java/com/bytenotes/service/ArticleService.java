package com.bytenotes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bytenotes.entity.Article;
import com.bytenotes.entity.Tag;
import com.bytenotes.mapper.ArticleMapper;
import com.bytenotes.mapper.TagMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleService extends ServiceImpl<ArticleMapper, Article> {

    private final JdbcTemplate jdbcTemplate;
    private final TagMapper tagMapper;

    public ArticleService(JdbcTemplate jdbcTemplate, TagMapper tagMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.tagMapper = tagMapper;
    }

    public Page<Article> listArticles(int page, int size, String category, Long tagId, String keyword) {
        Page<Article> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Article::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Article::getTitle, keyword).or().like(Article::getSummary, keyword));
        }
        if (tagId != null) {
            List<Long> articleIds = jdbcTemplate.queryForList(
                "SELECT article_id FROM article_tag WHERE tag_id = ?", Long.class, tagId);
            if (articleIds.isEmpty()) {
                pageParam.setRecords(List.of());
                pageParam.setTotal(0);
                return pageParam;
            }
            wrapper.in(Article::getId, articleIds);
        }
        wrapper.orderByDesc(Article::getCreatedAt);
        wrapper.select(Article::getId, Article::getTitle, Article::getSummary, Article::getCategory,
                Article::getCoverImage, Article::getViewCount, Article::getStatus,
                Article::getCreatedAt, Article::getUpdatedAt);
        Page<Article> result = page(pageParam, wrapper);
        result.getRecords().forEach(this::attachTags);
        return result;
    }

    @Transactional
    public Article getArticleDetail(Long id) {
        Article article = getById(id);
        if (article == null) return null;
        jdbcTemplate.update("UPDATE article SET view_count = view_count + 1 WHERE id = ?", id);
        article.setViewCount(article.getViewCount() + 1);
        attachTags(article);
        return article;
    }

    @Transactional
    public void createArticle(Article article, List<Long> tagIds) {
        article.setViewCount(0);
        if (article.getStatus() == null) article.setStatus(0);
        save(article);
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                jdbcTemplate.update("INSERT INTO article_tag (article_id, tag_id) VALUES (?, ?)",
                    article.getId(), tagId);
            }
        }
    }

    @Transactional
    public void updateArticle(Article article, List<Long> tagIds) {
        updateById(article);
        if (tagIds != null) {
            jdbcTemplate.update("DELETE FROM article_tag WHERE article_id = ?", article.getId());
            for (Long tagId : tagIds) {
                jdbcTemplate.update("INSERT INTO article_tag (article_id, tag_id) VALUES (?, ?)",
                    article.getId(), tagId);
            }
        }
    }

    @Transactional
    public void deleteArticle(Long id) {
        removeById(id);
        jdbcTemplate.update("DELETE FROM article_tag WHERE article_id = ?", id);
    }

    public List<String> listCategories() {
        return baseMapper.selectDistinctCategories();
    }

    private void attachTags(Article article) {
        List<Tag> tags = jdbcTemplate.query(
            "SELECT t.id, t.name FROM tag t INNER JOIN article_tag at2 ON t.id = at2.tag_id WHERE at2.article_id = ?",
            (rs, rowNum) -> {
                Tag tag = new Tag();
                tag.setId(rs.getLong("id"));
                tag.setName(rs.getString("name"));
                return tag;
            }, article.getId());
        article.setTags(tags);
    }
}
