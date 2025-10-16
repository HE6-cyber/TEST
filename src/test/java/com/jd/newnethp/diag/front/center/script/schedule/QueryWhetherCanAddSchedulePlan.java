package com.jd.newnethp.diag.front.center.script.schedule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.gw.plus.CheckPlusParam;
import com.jd.medicine.reservation.center.export.domain.gw.plus.PlusCheckDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.trade.center.export.core.param.HasPlusOrderDTO;
import com.jd.newnethp.trade.center.export.core.param.HasPlusOrderInSameTimeParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import groovy.lang.Binding;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 点击预约加号时候的校验接口
 * @Author liuxiaoye9
 * @Date 2024/07/20
 * @Description:
 * @Version 1.0
 */
public class QueryWhetherCanAddSchedulePlan extends SingletonScript {

    @Resource
    private DiagInfoQueryExport diagInfoQueryExport;

    /**
     * 医生信息服务
     */
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 排班计划服务
     */
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    /**
     * 预约服务业务类型Id
     */
    public static final Integer RESERVE_BUSINESS_TYPE_ID = 1102;

    /**
     * 预约服务Token
     */
    public static final String RESERVE_TOKEN = "ab321d";

    /**
     * 新的 根据医生id和skuId查询加号排班信息
     * @param
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryWhetherCanAddSchedulePlan-->getSchedulePlanWhether,入参param={}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject(binding.getVariables());
        String doctorId = jsonObject.getString("doctorId");
        Long scheduleId = jsonObject.getLong("scheduleId");
        String skuId = jsonObject.getString("skuId");
        String userPin = (String) binding.getVariable("pin");
        String appointmentTime = (String) binding.getVariable("appointmentTime");
        String segment = (String) binding.getVariable("segment");
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        try {
            DoctorAllInfo doctorBySkuId = doctorBaseInfoService.getDoctorBySkuId(Long.valueOf(skuId));
            if (DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorBySkuId.getDoctorSKUDTO().getOnSellStatus())){
                ClientInfo  clientInfo = getClientInfo();
                // 获取加号计划是否可约检查结果
                CheckPlusParam param = new CheckPlusParam();
                param.setDoctorId(Long.parseLong(doctorId));
                param.setScheduleId(scheduleId);
                param.setSkuId(Long.parseLong(skuId));
                Result<PlusCheckDTO> plusCheckDTOResult = schedulePlanExportService.getCheckPlusPlanInfoByScheduleId(param, clientInfo);
                logger.info("QueryWhetherCanAddSchedulePlan-->getCheckPlusPlanInfoByScheduleId,plusCheckDTOResult={}", JsonUtil.toJSONString(plusCheckDTOResult));
                if(plusCheckDTOResult != null && plusCheckDTOResult.getData() != null ){
                    PlusCheckDTO plusCheckDTO = plusCheckDTOResult.getData();
                    if (Objects.nonNull(plusCheckDTO) && null != plusCheckDTO.getCode()){
                        if(plusCheckDTO.getCode() == 1 && StringUtil.isNotBlank(userPin)){
                            HasPlusOrderDTO result1 = this.hasPlusOrderInSameTime(userPin, skuId, appointmentTime, segment);
                            result.put("whetherCanAdd",true);
                            logger.info("QueryWhetherCanAddSchedulePlan->run,result:{}", JsonUtil.toJSONString(result1));
                            assert result1 != null;
                            if(result1.getHasOrder()){
                                result.put("hasOrder",result1.getHasOrder());
                                result.put("orderId",result1.getOrderId());
                            }else{
                                result.put("hasOrder",result1.getHasOrder());
                            }

                        }else{
                            result.put("whetherCanAdd",false);
                            result.put("reasonDesc","当前时段暂不可约");
                        }
                    }
                }
            }
            logger.info("QueryWhetherCanAddSchedulePlan-->getSchedulePlanWhether,result={}", JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("QueryWhetherCanAddSchedulePlan->getSchedulePlanWhether exception error queryParam={}",JsonUtil.toJSONString(jsonObject),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询新门诊加号排班列表异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        RpcResultErrorCode tost = new RpcResultErrorCode("200010","该医生加号服务暂不可用");
        throw new BusinessException(tost);
    }

    private HasPlusOrderDTO hasPlusOrderInSameTime(String userPin, String skuId, String appointmentTime, String segment) {
        // 参数类型
        HasPlusOrderInSameTimeParam hasPlusOrderInSameTimeParam = new HasPlusOrderInSameTimeParam();
        hasPlusOrderInSameTimeParam.setUserPin(userPin);
        hasPlusOrderInSameTimeParam.setSkuId(Long.parseLong(skuId));
        hasPlusOrderInSameTimeParam.setAppointmentTime(appointmentTime);
        hasPlusOrderInSameTimeParam.setSegment(segment);
        try {
            logger.info("QueryWhetherCanAddSchedulePlan-->hasPlusOrderInSameTime rpc hasPlusOrderInSameTimeParam={}", JsonUtil.toJSONString(hasPlusOrderInSameTimeParam));
            Result<HasPlusOrderDTO> result = diagInfoQueryExport.hasPlusOrderInSameTime(new NhpClientInfo(),hasPlusOrderInSameTimeParam);
            logger.info("QueryWhetherCanAddSchedulePlan-->hasPlusOrderInSameTime rpc result={}", JsonUtil.toJSONString(result));
            if (!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                //error
                RpcResultErrorCode tost = new RpcResultErrorCode("200010", "该医生加号服务暂不可用");
                throw new BusinessException(tost);
            }
            return result.getData();
        }catch (Exception e){
            logger.error("QueryWhetherCanAddSchedulePlan->hasPlusOrderInSameTime exception error ",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询新门诊加号排班列表异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    /**
     * 创建用户参数
     *
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(RESERVE_BUSINESS_TYPE_ID);
        clientInfo.setToken(RESERVE_TOKEN);
        return clientInfo;
    }
}
