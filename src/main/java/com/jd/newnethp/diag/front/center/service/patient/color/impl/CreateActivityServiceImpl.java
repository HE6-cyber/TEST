package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.inventory.export.dto.DeductionActivityDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.CreateActivityParam;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.ActivityManageExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.CreateActivityService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 创建用户活动
 * @Author liuxiaoye9
 * @Date 2024/09/10 2:07 下午
 */
@Service
public class CreateActivityServiceImpl implements CreateActivityService {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CreateActivityServiceImpl.class);

    /**
     * 用于调用远程服务，管理和导出优惠券活动相关数据。
     */
    @Autowired
    private ActivityManageExportServiceRpc activityManageExportServiceRpc;

    /**
     * 创建用户活动
     * @param createActivityParam 优惠券活动参数，包含租户类型信息。
     * @return 是否成功创建活动。
     */
    @Override
    public boolean createActivity( CreateActivityParam createActivityParam) {
        // 赋值活动类型等信息
        DeductionActivityDTO deductionActivityDTO = new DeductionActivityDTO();
        BeanUtil.copyProperties(createActivityParam, deductionActivityDTO);
        // todo 如果某些字段为空，则自动赋值 前端传过来的可能只有PIN和活动类型， 每个PIN创建的活动都一样  用的真实的券，
        // 根据活动ID赋值活动名字 平台专属问诊优惠 || 医生专属问诊优惠
        if(deductionActivityDTO.getActivityTypeId().equals(96)){
            deductionActivityDTO.setActivityName("平台专属问诊优惠");
        }else if(deductionActivityDTO.getActivityTypeId().equals(95)){
            deductionActivityDTO.setActivityName("医生专属问诊优惠");
        }else if(deductionActivityDTO.getActivityTypeId().equals(97)){
            deductionActivityDTO.setActivityName("裂变拉新活动");
        }
        logger.info("CreateActivityServiceImpl-->createActivity-deductionActivityDTO={}", JSONObject.toJSONString(deductionActivityDTO));
        Boolean createResult = activityManageExportServiceRpc.createActivity(deductionActivityDTO);
        logger.info("CreateActivityServiceImpl-->createActivity-createResult={}", createResult);
        return createResult;
    }

}