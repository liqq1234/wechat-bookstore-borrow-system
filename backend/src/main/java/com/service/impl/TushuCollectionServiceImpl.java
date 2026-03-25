package com.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.utils.PageUtils;
import com.utils.Query;
import com.dao.TushuCollectionDao;
import com.entity.TushuCollectionEntity;
import com.service.TushuCollectionService;
import com.entity.view.TushuCollectionView;

@Service("tushuCollectionService")
public class TushuCollectionServiceImpl extends ServiceImpl<TushuCollectionDao, TushuCollectionEntity> implements TushuCollectionService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TushuCollectionView> page = new Query<TushuCollectionView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,params));
        return new PageUtils(page);
    }
}
