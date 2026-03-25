package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.utils.PageUtils;
import com.entity.BorrowRecordEntity;
import java.util.Map;

/**
 * 图书借阅记录 服务类
 */
public interface BorrowRecordService extends IService<BorrowRecordEntity> {
    PageUtils queryPage(Map<String, Object> params);

    /**
     * 借阅图书
     */
    void borrowBook(Integer tushuId, Integer yonghuId);

    /**
     * 还书
     */
    void returnBook(Integer recordId);

    /**
     * 续借
     */
    void renewBook(Integer recordId);
}
