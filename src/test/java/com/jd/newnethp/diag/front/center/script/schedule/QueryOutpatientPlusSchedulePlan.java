package com.jd.newnethp.diag.front.center.script.schedule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/9/20
 * @Description:
 * @Version 1.0
 */
public class QueryOutpatientPlusSchedulePlan extends SingletonScript {


    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    /**
     * 预约服务业务类型Id
     */
    public static final Integer RESERVE_BUSINESS_TYPE_ID = 1102;
    /**
     * 预约服务Token
     */
    public static final String RESERVE_TOKEN = "ab321d";
    /**
     * 根据医生id和skuId查询加号排班信息
     * 老接口在患者中心
     * functionId=NHPPDoctorBaseInfo/getSchedulePlanByDoctorAndSkuId
     * @param
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryOutpatientPlusSchedulePlan-->getSchedulePlanListByOrgId,入参param={}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject(binding.getVariables());
        String doctorId = jsonObject.getString("doctorId");
        String skuId = jsonObject.getString("skuId");
        try {

            DoctorAllInfo doctorBySkuId = doctorBaseInfoService.getDoctorBySkuId(Long.valueOf(skuId));
            if (DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorBySkuId.getDoctorSKUDTO().getOnSellStatus())){
                ClientInfo  clientInfo = getClientInfo();
                Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId, skuId, clientInfo);
                logger.info("QueryOutpatientPlusSchedulePlan-->getSchedulePlanListByOrgId,result={}", JsonUtil.toJSONString(schedulePlanListByOrgId));
                if(schedulePlanListByOrgId != null && schedulePlanListByOrgId.getData() != null ){
                    Map<String, Map<String, SchedulePlanDTO>> data = schedulePlanListByOrgId.getData();
                    if (Objects.nonNull(data) && !data.isEmpty()){
                        for(Map.Entry<String, Map<String, SchedulePlanDTO>> entry:data.entrySet()){
                            Map<String, SchedulePlanDTO> value = entry.getValue();
                            for (Map.Entry<String, SchedulePlanDTO> stringSchedulePlanDTOEntry : value.entrySet()) {
                                SchedulePlanDTO schedulePlanDTO = stringSchedulePlanDTOEntry.getValue();
                                hospitalBaseInfoService.replaceHospital(Arrays.asList(schedulePlanDTO),Arrays.asList("hospitalName"),String.valueOf(schedulePlanDTO.getHospitalId()),schedulePlanDTO.getClass());
                                logger.info("QueryOutpatientPlusSchedulePlan-->getSchedulePlanListByOrgId,schedulePlanDTO={}", JsonUtil.toJSONString(schedulePlanDTO));
                            }
                        }
                    }
                    return data;
                }
            }
        }catch (Exception e){
            logger.error("QueryOutpatientPlusSchedulePlan->getSchedulePlanListByOrgId exception error queryParam={}",JsonUtil.toJSONString(jsonObject),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询门诊加号排班列表异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        RpcResultErrorCode tost = new RpcResultErrorCode("200010","该医生加号服务暂不可用");
        throw new BusinessException(tost);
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
