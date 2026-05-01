package com.bytenotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bytenotes.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
