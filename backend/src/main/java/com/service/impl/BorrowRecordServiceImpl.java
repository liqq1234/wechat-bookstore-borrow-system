package com.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.BorrowRecordDao;
import com.entity.BorrowRecordEntity;
import com.entity.TushuEntity;
import com.entity.view.BorrowRecordView;
import com.service.BorrowRecordService;
import com.service.TushuService;
import com.service.YonghuService;
import com.entity.YonghuEntity;
import com.utils.PageUtils;
import com.utils.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 图书借阅记录 服务实现类
 */
@Service("borrowRecordService")
@Transactional
public class BorrowRecordServiceImpl extends ServiceImpl<BorrowRecordDao, BorrowRecordEntity> implements BorrowRecordService {

    @Autowired
    private TushuService tushuService;

    @Autowired
    private YonghuService yonghuService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        if(params != null && (params.get("limit") == null || params.get("page") == null)){
            params.put("page","1");
            params.put("limit","10");
        }
        Page<BorrowRecordView> page = new Query<BorrowRecordView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page, params));
        return new PageUtils(page);
    }

    @Override
    public void borrowBook(Integer tushuId, Integer yonghuId) {
        // 1. 检查图书状态
        TushuEntity tushu = tushuService.selectById(tushuId);
        if (tushu == null) {
            throw new RuntimeException("图书不存在");
        }
        if (tushu.getTushuKucunNumber() <= 0) {
            throw new RuntimeException("该图书库存不足");
        }

        // 2. 检查用户借阅限制
        // 查找用户当前“借阅中”或“已逾期”的记录
        List<BorrowRecordEntity> activeRecords = this.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<BorrowRecordEntity>()
                        .eq("yonghu_id", yonghuId)
                        .in("borrow_status_types", Arrays.asList(1, 3))
        );

        if (activeRecords.size() >= 3) {
            throw new RuntimeException("借阅失败：每人最多只能同时借阅 3 本图书");
        }

        // 3. 检查是否有逾期记录
        for (BorrowRecordEntity record : activeRecords) {
            if (record.getBorrowStatusTypes() == 3) {
                throw new RuntimeException("借阅失败：您有逾期未还的图书，请先归还");
            }
        }

        // 4. 检查并扣除积分
        YonghuEntity<?> user = yonghuService.selectById(yonghuId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        int cost = tushu.getTushuNewMoney().intValue(); // 借阅所需积分
        if (user.getYonghuPoints() == null || user.getYonghuPoints() < cost) {
            throw new RuntimeException("借阅失败：积分不足，借阅此书需要 " + cost + " 积分，您当前仅有 " + (user.getYonghuPoints() == null ? 0 : user.getYonghuPoints()) + " 积分");
        }

        // 5. 创建借阅记录
        BorrowRecordEntity record = new BorrowRecordEntity();
        record.setBorrowRecordUuidNumber(String.valueOf(System.currentTimeMillis()));
        record.setTushuId(tushuId);
        record.setYonghuId(yonghuId);
        record.setBorrowTime(new Date());
        
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 30);
        record.setDueTime(cal.getTime());
        
        record.setBorrowStatusTypes(1); // 借阅中
        record.setCreateTime(new Date());

        this.insert(record);

        // 6. 扣减库存和积分
        tushu.setTushuKucunNumber(tushu.getTushuKucunNumber() - 1);
        tushuService.updateById(tushu);
        
        user.setYonghuPoints(user.getYonghuPoints() - cost);
        yonghuService.updateById(user);
    }

    @Override
    public void returnBook(Integer recordId) {
        BorrowRecordEntity record = this.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getBorrowStatusTypes() == 2) {
            throw new RuntimeException("图书已归还，请勿重复操作");
        }

        // 1. 更新记录状态
        record.setReturnTime(new Date());
        record.setBorrowStatusTypes(2); // 已归还
        this.updateById(record);

        // 2. 增加图书库存
        TushuEntity tushu = tushuService.selectById(record.getTushuId());
        if (tushu != null) {
            tushu.setTushuKucunNumber(tushu.getTushuKucunNumber() + 1);
            tushuService.updateById(tushu);
        }
    }

    @Override
    public void renewBook(Integer recordId) {
        BorrowRecordEntity record = this.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getBorrowStatusTypes() != 1) {
            throw new RuntimeException("只有“借阅中”的图书可以续借");
        }

        // 延长 30 天
        Calendar cal = Calendar.getInstance();
        cal.setTime(record.getDueTime());
        cal.add(Calendar.DAY_OF_MONTH, 30);
        record.setDueTime(cal.getTime());
        
        this.updateById(record);
    }
}
