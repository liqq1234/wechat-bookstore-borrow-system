package com.controller;

import java.util.*;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.entity.*;
import com.entity.view.*;
import com.service.*;
import com.utils.PageUtils;
import com.utils.R;
import com.alibaba.fastjson.*;

/**
 * 充值记录
 * 后端接口
 */
@RestController
@RequestMapping("/rechargeRecord")
public class RechargeRecordController {
    private static final Logger logger = LoggerFactory.getLogger(RechargeRecordController.class);

    @Autowired
    private RechargeRecordService rechargeRecordService;

    @Autowired
    private DictionaryService dictionaryService;

    /**
    * 后端列表
    */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.info("rechargeRecord page方法:,,params:{}",JSONObject.toJSONString(params));
        String role = String.valueOf(request.getSession().getAttribute("role"));
        if("用户".equals(role))
            params.put("yonghuId",request.getSession().getAttribute("userId"));
        if(params.get("orderBy")==null || "".equals(params.get("orderBy"))){
            params.put("orderBy","id");
        }
        PageUtils page = rechargeRecordService.queryPage(params);

        //字典表数据转换
        @SuppressWarnings("unchecked")
        List<RechargeRecordView> list =(List<RechargeRecordView>)page.getList();
        for(RechargeRecordView c:list){
            //修改对应字典表字段
            dictionaryService.dictionaryConvert(c, request);
        }
        return R.ok().put("data", page);
    }

    /**
    * 后端详情
    */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        RechargeRecordEntity rechargeRecord = rechargeRecordService.selectById(id);
        return R.ok().put("data", rechargeRecord);
    }

    /**
    * 后端保存
    */
    @RequestMapping("/save")
    public R save(@RequestBody RechargeRecordEntity rechargeRecord){
        rechargeRecord.setCreateTime(new Date());
        rechargeRecord.setInsertTime(new Date());
        rechargeRecordService.insert(rechargeRecord);
        return R.ok();
    }

    /**
    * 添加充值记录
    */
    @RequestMapping("/add")
    public R add(@RequestBody RechargeRecordEntity rechargeRecord){
        System.out.println("RECHARGE_RECORD_ADD_START");
        logger.info("rechargeRecord add方法:,,rechargeRecord:{}",JSONObject.toJSONString(rechargeRecord));
        rechargeRecord.setCreateTime(new Date());
        rechargeRecord.setInsertTime(new Date());
        rechargeRecord.setRechargeRecordUuidNumber(String.valueOf(new Date().getTime()));
        System.out.println("RECHARGE_RECORD_INSERTING: " + rechargeRecord.getRechargeMoney());
        rechargeRecordService.insert(rechargeRecord);
        return R.ok();
    }

    /**
    * 删除
    */
    @RequestMapping("/delete")
    public R delete(@RequestBody Integer[] ids){
        rechargeRecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
