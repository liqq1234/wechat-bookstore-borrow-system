package com.entity.view;

import com.entity.TushuCollectionEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;

@TableName("tushu_collection")
public class TushuCollectionView extends TushuCollectionEntity {
    private static final long serialVersionUID = 1L;

    private String tushuName;
    private String tushuPhoto;
    private String yonghuName;

    public TushuCollectionView() {}

    public TushuCollectionView(TushuCollectionEntity entity) {
        try {
            BeanUtils.copyProperties(this, entity);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public String getTushuName() { return tushuName; }
    public void setTushuName(String tushuName) { this.tushuName = tushuName; }
    public String getTushuPhoto() { return tushuPhoto; }
    public void setTushuPhoto(String tushuPhoto) { this.tushuPhoto = tushuPhoto; }
    public String getYonghuName() { return yonghuName; }
    public void setYonghuName(String yonghuName) { this.yonghuName = yonghuName; }
}
