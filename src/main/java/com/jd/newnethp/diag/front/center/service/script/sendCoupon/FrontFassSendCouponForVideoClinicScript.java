package com.jd.newnethp.diag.front.center.service.script.sendCoupon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityRelationQueryDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.DeductionRelationDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckRequirementDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 根据sceneCode调用灌视频优惠券的脚本 直接灌券 不参加活动了 相当于活动类型 活动 还有relation都设定好了 activityType
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是视频问诊单的进行中已完成事件就写入黑名单
 * 新人服务：视频问诊判断是否是新人的脚本
 * @author liuxiaoye9
 */
public class FrontFassSendCouponForVideoClinicScript extends SingletonScript {

    /**
     * 领取优惠券活动
     */
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 根据活动类型查询活动信息
     */
    @Autowired
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendCouponForVideoClinicScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.getVariable("sceneCode")) || Objects.isNull(binding.getVariable("userPin"))) {
            logger.error("FrontFassSendCouponForVideoClinicScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        // 和徐恒 鹏宇三方讨论 视频新人的 将活动类型 活动 还有relation都默认创建好，前端传活动类型就能查到活动ID了
        // 根据活动类型查询活动信息
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        Object object =  binding.getVariable("newUserCheckRequirementDTO");
        if (object instanceof String) {
            NewUserCheckRequirementDTO newUserCheckRequirementDTO = JSONObject.parseObject((String) object,NewUserCheckRequirementDTO.class);
            activityQueryParam.setActivityType(newUserCheckRequirementDTO.getActivityType());
        }
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByType(activityQueryParam);
        if(CollectionUtil.isEmpty(activityInfoDTOList)){
            return null;
        }
        // 根据活动ID查relation参与活动的人 本次是虚拟的用户属于系统创建 是有一个，所以取返参第一个就行了
        ActivityRelationQueryDTO param = new ActivityRelationQueryDTO();
        param.setActivityId(activityInfoDTOList.get(0).getActivityId());
        Pagination<DeductionRelationDTO> deductionRelationDTOPagination = deductionInfoExportServiceRpc.getRelationByActivityId(param);
        Long spuId=null;
        if(null!=deductionRelationDTOPagination && CollectionUtil.isNotEmpty(deductionRelationDTOPagination.getData())){
            List<DeductionRelationDTO> deductionRelationDTOS = deductionRelationDTOPagination.getData();
            spuId = deductionRelationDTOS.get(0).getSpuId();
        }
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setUserPin((String) binding.getVariable("userPin"));
        activityExecuteParam.setActivityId(activityInfoDTOList.get(0).getActivityId());
        activityExecuteParam.setPatientId(spuId);
        activityExecuteParam.setType(2);
        // 调用发送优惠券接口
        ActivityResultDTO activityResultDTO = deductionInfoRpc.receiveVirtualCoupon(activityExecuteParam);
        logger.info("FrontFassSendCouponForVideoClinicScript-receiveVirtualCoupon->activityResultDTO={}", JsonUtil.toJSONString(activityResultDTO));
        return activityResultDTO;
    }

}
