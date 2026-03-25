package com.controller;

import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.text.SimpleDateFormat;
import com.alibaba.fastjson.JSONObject;
import java.util.*;
import org.springframework.beans.BeanUtils;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.context.ContextLoader;
import javax.servlet.ServletContext;
import com.service.TokenService;
import com.utils.*;
import java.lang.reflect.InvocationTargetException;

import com.service.DictionaryService;
import org.apache.commons.lang3.StringUtils;
import com.annotation.IgnoreAuth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.entity.*;
import com.entity.view.*;
import com.service.*;
import com.utils.PageUtils;
import com.utils.R;
import com.alibaba.fastjson.*;

/**
 * 图书收藏
 * 后端接口
 */
@RestController
@Controller
@RequestMapping("/tushuCollection")
public class TushuCollectionController {
    private static final Logger logger = LoggerFactory.getLogger(TushuCollectionController.class);

    @Autowired
    private TushuCollectionService tushuCollectionService;

    @Autowired
    private TokenService tokenService;
    @Autowired
    private DictionaryService dictionaryService;
    @Autowired
    private TushuService tushuService;
    @Autowired
    private YonghuService yonghuService;

    /**
    * 后端列表
    */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("page方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));
        String role = String.valueOf(request.getSession().getAttribute("role"));
        if("用户".equals(role))
            params.put("yonghuId",request.getSession().getAttribute("userId"));
        if(params.get("orderBy")==null || "".equals(params.get("orderBy"))){
            params.put("orderBy","id");
        }
        PageUtils page = tushuCollectionService.queryPage(params);

        //字典表数据转换
        List<TushuCollectionView> list =(List<TushuCollectionView>)page.getList();
        for(TushuCollectionView c:list){
            dictionaryService.dictionaryConvert(c, request);
        }
        return R.ok().put("data", page);
    }

    /**
    * 后端详情
    */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id, HttpServletRequest request){
        logger.debug("info方法:,,Controller:{},,id:{}",this.getClass().getName(),id);
        TushuCollectionEntity tushuCollection = tushuCollectionService.selectById(id);
        if(tushuCollection !=null){
            TushuCollectionView view = new TushuCollectionView();
            BeanUtils.copyProperties( tushuCollection , view );
            dictionaryService.dictionaryConvert(view, request);
            return R.ok().put("data", view);
        }else {
            return R.error(511,"查不到数据");
        }
    }

    /**
    * 后端保存
    */
    @RequestMapping("/save")
    public R save(@RequestBody TushuCollectionEntity tushuCollection, HttpServletRequest request){
        logger.debug("save方法:,,Controller:{},,tushuCollection:{}",this.getClass().getName(),tushuCollection.toString());
        tushuCollection.setInsertTime(new Date());
        tushuCollection.setCreateTime(new Date());
        tushuCollectionService.insert(tushuCollection);
        return R.ok();
    }

    /**
    * 后端修改
    */
    @RequestMapping("/update")
    public R update(@RequestBody TushuCollectionEntity tushuCollection, HttpServletRequest request){
        logger.debug("update方法:,,Controller:{},,tushuCollection:{}",this.getClass().getName(),tushuCollection.toString());
        tushuCollectionService.updateById(tushuCollection);
        return R.ok();
    }

    /**
    * 删除
    */
    @RequestMapping("/delete")
    public R delete(@RequestBody Integer[] ids){
        logger.debug("delete:,,Controller:{},,ids:{}",this.getClass().getName(),ids.toString());
        tushuCollectionService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
    * 前端列表
    */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("list方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));

        if(StringUtil.isEmpty(String.valueOf(params.get("orderBy")))){
            params.put("orderBy","id");
        }
        PageUtils page = tushuCollectionService.queryPage(params);

        List<TushuCollectionView> list =(List<TushuCollectionView>)page.getList();
        for(TushuCollectionView c:list)
            dictionaryService.dictionaryConvert(c, request);
        return R.ok().put("data", page);
    }

    /**
    * 前端保存
    */
    @RequestMapping("/add")
    public R add(@RequestBody TushuCollectionEntity tushuCollection, HttpServletRequest request){
        logger.debug("add方法:,,Controller:{},,tushuCollection:{}",this.getClass().getName(),tushuCollection.toString());
        tushuCollection.setInsertTime(new Date());
        tushuCollection.setCreateTime(new Date());
        tushuCollectionService.insert(tushuCollection);
        return R.ok();
    }
}
