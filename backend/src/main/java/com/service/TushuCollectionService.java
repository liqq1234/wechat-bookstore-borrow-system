package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.utils.PageUtils;
import com.entity.TushuCollectionEntity;
import java.util.Map;

public interface TushuCollectionService extends IService<TushuCollectionEntity> {
    PageUtils queryPage(Map<String, Object> params);
}
