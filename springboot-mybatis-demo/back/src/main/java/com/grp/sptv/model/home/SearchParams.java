package com.grp.sptv.model.home;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SearchParams {
    @TableField("province")
    private String province;
    @TableField("district")
    private String district;
    @TableField("hux")
    private String hux;
    @TableField("fitment")
    private String fitment;
    @TableField("type1")
    private String type1;
    @TableField("year")
    private String year;
    @TableField("minPrice")
    private Double minPrice;
    @TableField("maxPrice")
    private Double maxPrice;
    @TableField("minArea")
    private Double minArea;
    @TableField("maxArea")
    private Double maxArea;
    public String getHux() {
        return hux;
    }
}
