package com.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.entity.TushuCollectionEntity;
import com.entity.view.TushuCollectionView;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface TushuCollectionDao extends BaseMapper<TushuCollectionEntity> {
    List<TushuCollectionView> selectListView(Pagination page, @Param("params") Map<String, Object> params);
    List<TushuCollectionView> selectListView(@Param("params") Map<String, Object> params);
}
