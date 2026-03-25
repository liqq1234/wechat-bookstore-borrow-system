package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;

/**
 * 图书借阅记录
 */
@TableName("borrow_record")
public class BorrowRecordEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @TableField(value = "id")
    private Integer id;

    /**
     * 借阅记录编号
     */
    @TableField(value = "borrow_record_uuid_number")
    private String borrowRecordUuidNumber;

    /**
     * 图书
     */
    @TableField(value = "tushu_id")
    private Integer tushuId;

    /**
     * 用户
     */
    @TableField(value = "yonghu_id")
    private Integer yonghuId;

    /**
     * 借阅时间
     */
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    @TableField(value = "borrow_time", fill = FieldFill.INSERT)
    private Date borrowTime;

    /**
     * 应还时间
     */
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    @TableField(value = "due_time")
    private Date dueTime;

    /**
     * 实际归还时间
     */
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    @TableField(value = "return_time")
    private Date returnTime;

    /**
     * 借阅状态
     */
    @TableField(value = "borrow_status_types")
    private Integer borrowStatusTypes;

    /**
     * 创建时间
     */
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBorrowRecordUuidNumber() {
        return borrowRecordUuidNumber;
    }

    public void setBorrowRecordUuidNumber(String borrowRecordUuidNumber) {
        this.borrowRecordUuidNumber = borrowRecordUuidNumber;
    }

    public Integer getTushuId() {
        return tushuId;
    }

    public void setTushuId(Integer tushuId) {
        this.tushuId = tushuId;
    }

    public Integer getYonghuId() {
        return yonghuId;
    }

    public void setYonghuId(Integer yonghuId) {
        this.yonghuId = yonghuId;
    }

    public Date getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(Date borrowTime) {
        this.borrowTime = borrowTime;
    }

    public Date getDueTime() {
        return dueTime;
    }

    public void setDueTime(Date dueTime) {
        this.dueTime = dueTime;
    }

    public Date getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(Date returnTime) {
        this.returnTime = returnTime;
    }

    public Integer getBorrowStatusTypes() {
        return borrowStatusTypes;
    }

    public void setBorrowStatusTypes(Integer borrowStatusTypes) {
        this.borrowStatusTypes = borrowStatusTypes;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
