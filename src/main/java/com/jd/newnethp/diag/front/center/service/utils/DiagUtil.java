package com.jd.newnethp.diag.front.center.service.utils;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import org.slf4j.Logger;

/**
 * @Classname UserBeneficialUtil
 * @Description 权益属性提取工具类
 * @Date 2023/5/19 10:21 上午
 * @Created by xuheng
 */
public class DiagUtil {
    private static final Logger logger = LogUtil.getLogger(DiagUtil.class);
    /**
     * @param nethpDiagInfo
     * 获取问诊单中的量表id
     * @return scaleId
     */
    public static String getScaleId(NethpDiagInfo nethpDiagInfo){
        String scaleId= null;
        if (nethpDiagInfo != null && StringUtil.isEmpty(nethpDiagInfo.getBusinessData())){
            logger.info("DiagUtil#getScaleId is null");
            return scaleId;
        }
        String businessData = nethpDiagInfo.getBusinessData();
        if (StringUtil.isNotEmpty(businessData)){
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            if (jsonObject.containsKey("scaleId")){
                scaleId = jsonObject.getString("scaleId");
            }
        }
        return scaleId;
    }

    /**
     * @param nethpDiagInfo
     * 获取问诊单中的量表名称
     * @return scaleName
     */
    public static String getScaleName(NethpDiagInfo nethpDiagInfo){
        String scaleId= null;
        if (nethpDiagInfo != null && StringUtil.isEmpty(nethpDiagInfo.getBusinessData())){
            logger.info("DiagUtil#getScaleName is null");
            return scaleId;
        }
        String businessData = nethpDiagInfo.getBusinessData();
        if (StringUtil.isNotEmpty(businessData)){
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            if (jsonObject.containsKey("scaleName")){
                scaleId = jsonObject.getString("scaleName");
            }
        }
        return scaleId;
    }

    /**
     * @param nethpDiagInfo
     * 获取问诊单中的量表头图
     * @return scaleName
     */
    public static String getScaleHeaderImage(NethpDiagInfo nethpDiagInfo){
        String scaleId= null;
        if (nethpDiagInfo != null && StringUtil.isEmpty(nethpDiagInfo.getBusinessData())){
            logger.info("DiagUtil#getScaleHeaderImage is null");
            return scaleId;
        }
        String businessData = nethpDiagInfo.getBusinessData();
        if (StringUtil.isNotEmpty(businessData)){
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            if (jsonObject.containsKey("headerImage")){
                scaleId = jsonObject.getString("headerImage");
            }
        }
        return scaleId;
    }
}
