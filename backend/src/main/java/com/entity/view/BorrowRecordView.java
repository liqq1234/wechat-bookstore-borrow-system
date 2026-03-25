package com.entity.view;

import com.entity.BorrowRecordEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.io.Serializable;

/**
 * 图书借阅记录 后端返回视图实体辅助类
 */
@TableName("borrow_record")
public class BorrowRecordView extends BorrowRecordEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 借阅状态的值
     */
    private String borrowStatusValue;

    //级联表 tushu
    private String tushuName;
    private String isbn;
    private String tushuPhoto;
    private String tushuZuozhe;
    private String tushuChubanshe;
    private Integer tushuTypes;
    private String tushuValue;
    private Integer tushuKucunNumber;

    //级联表 yonghu
    private String yonghuName;
    private String yonghuPhoto;
    private String yonghuPhone;

    public BorrowRecordView() {
    }

    public BorrowRecordView(BorrowRecordEntity borrowRecordEntity) {
        try {
            BeanUtils.copyProperties(this, borrowRecordEntity);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public String getBorrowStatusValue() {
        return borrowStatusValue;
    }

    public void setBorrowStatusValue(String borrowStatusValue) {
        this.borrowStatusValue = borrowStatusValue;
    }

    public String getTushuName() {
        return tushuName;
    }

    public void setTushuName(String tushuName) {
        this.tushuName = tushuName;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTushuPhoto() {
        return tushuPhoto;
    }

    public void setTushuPhoto(String tushuPhoto) {
        this.tushuPhoto = tushuPhoto;
    }

    public String getTushuZuozhe() {
        return tushuZuozhe;
    }

    public void setTushuZuozhe(String tushuZuozhe) {
        this.tushuZuozhe = tushuZuozhe;
    }

    public String getTushuChubanshe() {
        return tushuChubanshe;
    }

    public void setTushuChubanshe(String tushuChubanshe) {
        this.tushuChubanshe = tushuChubanshe;
    }

    public Integer getTushuTypes() {
        return tushuTypes;
    }

    public void setTushuTypes(Integer tushuTypes) {
        this.tushuTypes = tushuTypes;
    }

    public String getTushuValue() {
        return tushuValue;
    }

    public void setTushuValue(String tushuValue) {
        this.tushuValue = tushuValue;
    }

    public Integer getTushuKucunNumber() {
        return tushuKucunNumber;
    }

    public void setTushuKucunNumber(Integer tushuKucunNumber) {
        this.tushuKucunNumber = tushuKucunNumber;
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
}
