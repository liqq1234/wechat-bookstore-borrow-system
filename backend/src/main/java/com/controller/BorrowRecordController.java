package com.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utils.R;
import com.utils.PageUtils;
import com.utils.CommonUtil;
import com.service.BorrowRecordService;
import com.entity.view.BorrowRecordView;
import com.entity.BorrowRecordEntity;

/**
 * 图书借阅记录
 * 后端接口
 */
@RestController
@RequestMapping("/borrowRecord")
public class BorrowRecordController {
    private static final Logger logger = LoggerFactory.getLogger(BorrowRecordController.class);

    @Autowired
    private BorrowRecordService borrowRecordService;

    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("page方法:,,Controller:{},,params:{}",this.getClass().getName(),params);
        if(params.get("orderBy")==null || "".equals(params.get("orderBy"))){
            params.put("orderBy","id");
        }
        String role = String.valueOf(request.getSession().getAttribute("role"));
        if(role.equals("用户")){
            params.put("yonghuId",request.getSession().getAttribute("userId"));
        }
        PageUtils page = borrowRecordService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
     * 借阅图书
     */
    @PostMapping("/borrow")
    public R borrow(@RequestBody Map<String, Integer> params, HttpServletRequest request){
        Integer tushuId = params.get("tushuId");
        Integer yonghuId = (Integer) request.getSession().getAttribute("userId");
        if(yonghuId == null){
            return R.error("请先登录");
        }
        try {
            borrowRecordService.borrowBook(tushuId, yonghuId);
            return R.ok("借阅成功");
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    /**
     * 归还图书
     */
    @PostMapping("/return")
    public R returnBook(@RequestBody Map<String, Integer> params){
        Integer recordId = params.get("id");
        try {
            borrowRecordService.returnBook(recordId);
            return R.ok("归还成功");
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    /**
     * 续借图书
     */
    @PostMapping("/renew")
    public R renewBook(@RequestBody Map<String, Integer> params){
        Integer recordId = params.get("id");
        try {
            borrowRecordService.renewBook(recordId);
            return R.ok("续借成功");
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    /**
     * 详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        BorrowRecordEntity borrowRecord = borrowRecordService.selectById(id);
        if(borrowRecord != null){
            return R.ok().put("data", borrowRecord);
        }else {
            return R.error("详情未找到");
        }
    }
}
