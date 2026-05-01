package com.bytenotes.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bytenotes.entity.Tag;
import com.bytenotes.mapper.TagMapper;
import org.springframework.stereotype.Service;

@Service
public class TagService extends ServiceImpl<TagMapper, Tag> {
}
