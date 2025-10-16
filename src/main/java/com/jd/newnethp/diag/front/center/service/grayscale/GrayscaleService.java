package com.jd.newnethp.diag.front.center.service.grayscale;


import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;

import java.util.Map;

/**
 * 灰度工具
 * @author zhangkai317
 * @date 2021年05月12日
 */
public interface GrayscaleService {

    /**
     * 简单灰度模式
     * @param grayscaleId 灰度id
     * @param grayscaleTarget 灰度目标(pin,id,电话号等等)
     * @param defaultResult 默认灰度返回值,当灰度发生错误或者灰度id没找到时定义的返回值,默认为true
     * @return 灰度结果
     */
    boolean simpleGrayscale(String grayscaleId,String grayscaleTarget,Boolean... defaultResult);

    /**
     * 页面ab
     * @return
     */
    Boolean pageSimpleGrayscale(PageABTestDTO pageABTestDTO);

    /**
     * 页面ab-试金石
     * @return
     */
    PageTouchstoneResult pageTouchstone(PageABTestDTO pageABTestDTO);

    /**
     * 试金石实验
     *
     * @param pin 用户pin
     * @param ABName ducc配置中的实验key
     * @param paramMap 额外参数
     * @param boolDefaultValue 默认值（入参默认值会覆盖配置默认值，如果使用配置默认值可以不传此参数）
     * @return 实验结果
     */
    PageTouchstoneResult pageTouchstone(String pin, String ABName, Map<String,Object> paramMap, Boolean boolDefaultValue);


    /**
     * 业务实验
     * @param param
     * @return
     */
    BusinessTouchstoneResult getBusinessTouchstoneResult(BusinessTouchstoneParam param);
}
