package com.jd.newnethp.diag.front.center.script.imageTextSubmitService;

import IceInternal.Ex;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

public class FrontFassGetSubmitOrderCardScene extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 权益业务场景与问诊场景值映射-- 医生
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_IMAGETEXT = new HashMap<Integer, Integer>() {{put(407, 505);put(495, 505);put(496, 494);put(484, 413);}};
    /**
     * 权益业务场景与问诊场景值映射 -- 非医
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_IMAGETEXT_NONDOCTOR = new HashMap<Integer, Integer>() {{put(407, 526);put(495, 526);put(496, 494);put(484, 413);}};


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetSubmitOrderCardScene script binging={}", JsonUtil.toJSONString(binding));
        JSONObject param = (JSONObject) binding.getVariables();
        Long beneficialId = param.getLong("beneficialId");
        Long skuId = param.getLong("skuId");
        String tenantType = param.getString("tenantType");

        String userPin  = (String) binding.getVariable("pin");
        if (Objects.isNull(beneficialId)){
            return  null;
        }
        try {
            UserBeneficialDTO  userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin,beneficialId);

            if (userBeneficialDTO == null){
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("PhoneDiagQueryServiceVega error, logId=%s, 权益信息为空", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            if (Objects.equals(userBeneficialDTO.getResidueCount(), 0)){
                logger.info("FrontFassGetSubmitOrderCardScene warn｜beneficialId权益已用完!");
                return null;
            }
            if (!BENEFICIALATTRIBUTE_DIAGSCENE_IMAGETEXT.containsKey(userBeneficialDTO.getBeneficialAttribute()) || !BENEFICIALATTRIBUTE_DIAGSCENE_IMAGETEXT_NONDOCTOR.containsKey(userBeneficialDTO.getBeneficialAttribute())){
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("FrontFassGetSubmitOrderCardScene error, logId=%s, 权益绑定服务类型错误", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            List<EquityCategoryDoctorDTO> itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(beneficialId);
            if (CollectionUtil.isEmpty(itemDoctorInfo)){
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("FrontFassGetSubmitOrderCardScene error, logId=%s, 权益未绑定sku", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            Set<Long> skuCollect = itemDoctorInfo.stream().map(item -> item.getSkuId()).collect(Collectors.toSet());
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setSkuId(skuId);
            clientParam.setTenantId(tenantType);
            DoctorServiceInfoClientDTO doctorServiceInfo = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
            if (Objects.isNull(doctorServiceInfo)){
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("FrontFassGetSubmitOrderCardScene error, logId=%s, 根据sku查询医生为null", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            Integer onSellStatus = doctorServiceInfo.getOnSellStatus();
            // 如果是上架状态
            if (skuCollect.contains(skuId) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(onSellStatus)){
                Integer cardScene = 151;
                HashMap<Object, Object> result = Maps.newHashMap();
                //submit_order_card_info_151
                result.put("orderCardScene",cardScene);
                return result;
            }
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("FrontFassGetSubmitOrderCardScene error, logId=%s, sku已经下架", MDC.get(SystemConstant.RX_LOGID)));
        }catch (BusinessException e){
            logger.error("FrontFassGetSubmitOrderCardScene error｜beneficialId={}",beneficialId);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("FrontFassGetSubmitOrderCardScene error, logId=%s,获取定向图文提单场景异常", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }
}
