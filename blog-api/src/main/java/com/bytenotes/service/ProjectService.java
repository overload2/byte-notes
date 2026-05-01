package com.bytenotes.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bytenotes.entity.Project;
import com.bytenotes.mapper.ProjectMapper;
import org.springframework.stereotype.Service;

@Service
public class ProjectService extends ServiceImpl<ProjectMapper, Project> {
}
