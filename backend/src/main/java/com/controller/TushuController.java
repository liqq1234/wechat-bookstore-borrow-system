package com.controller;

import java.util.*;
import javax.servlet.http.HttpServletRequest;
import com.annotation.IgnoreAuth;
import com.alibaba.fastjson.JSONObject;
import com.utils.StringUtil;
import com.service.DictionaryService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utils.R;
import com.utils.PageUtils;
import com.service.TushuService;
import com.entity.TushuEntity;
import com.entity.view.TushuView;

/**
 * 图书
 * 后端接口
 */
@RestController
@RequestMapping("/tushu")
public class TushuController {
    private static final Logger logger = LoggerFactory.getLogger(TushuController.class);

    @Autowired
    private TushuService tushuService;

    @Autowired
    private DictionaryService dictionaryService;

    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("page方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));
        if(params.get("orderBy")==null || "".equals(params.get("orderBy"))){
            params.put("orderBy","id");
        }
        PageUtils page = tushuService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
    * 前端列表
    */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("list方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));

        // 没有指定排序字段就默认id倒序
        if(StringUtil.isEmpty(String.valueOf(params.get("orderBy")))){
            params.put("orderBy","id");
        }
        PageUtils page = tushuService.queryPage(params);

        //字典表数据转换
        List<TushuView> list =(List<TushuView>)page.getList();
        for(TushuView c:list)
            dictionaryService.dictionaryConvert(c, request); //修改对应字典表字段
        return R.ok().put("data", page);
    }

    /**
     * 详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id, HttpServletRequest request){
        TushuEntity tushu = tushuService.selectById(id);
        if(tushu != null){
            return R.ok().put("data", tushu);
        }else {
            return R.error("详情未找到");
        }
    }

    /**
     * 保存
     */
    @PostMapping("/save")
    public R save(@RequestBody TushuEntity tushu){
        tushu.setCreateTime(new Date());
        tushu.setTushuDelete(1);
        tushuService.insert(tushu);
        return R.ok();
    }

    /**
     * 修改
     */
    @PostMapping("/update")
    public R update(@RequestBody TushuEntity tushu){
        tushuService.updateById(tushu);
        return R.ok();
    }

    /**
     * 删除
     */
    @PostMapping("/delete")
    public R delete(@RequestBody Integer[] ids){
        tushuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
