package com.bytenotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bytenotes.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    @Select("SELECT DISTINCT category FROM article WHERE category IS NOT NULL AND category != ''")
    List<String> selectDistinctCategories();
}
