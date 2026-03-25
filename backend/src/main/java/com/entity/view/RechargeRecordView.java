package com.entity.view;

import com.entity.RechargeRecordEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;

/**
 * 充值记录
 * 后端返回视图实体辅助类
 */
@TableName("recharge_record")
public class RechargeRecordView extends RechargeRecordEntity {
    private static final long serialVersionUID = 1L;

    // 级联表 yonghu
    /**
     * 用户姓名
     */
    private String yonghuName;
    /**
     * 头像
     */
    private String yonghuPhoto;
    /**
     * 联系方式
     */
    private String yonghuPhone;
    /**
     * 邮箱
     */
    private String yonghuEmail;

    public RechargeRecordView() {
    }

    public RechargeRecordView(RechargeRecordEntity rechargeRecordEntity) {
        try {
            BeanUtils.copyProperties(this, rechargeRecordEntity);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public String getYonghuName() {
        return yonghuName;
    }

    public void setYonghuName(String yonghuName) {
        this.yonghuName = yonghuName;
    }

    public String getYonghuPhoto() {
        return yonghuPhoto;
    }

    public void setYonghuPhoto(String yonghuPhoto) {
        this.yonghuPhoto = yonghuPhoto;
    }

    public String getYonghuPhone() {
        return yonghuPhone;
    }

    public void setYonghuPhone(String yonghuPhone) {
        this.yonghuPhone = yonghuPhone;
    }

    public String getYonghuEmail() {
        return yonghuEmail;
    }

    public void setYonghuEmail(String yonghuEmail) {
        this.yonghuEmail = yonghuEmail;
    }
}
