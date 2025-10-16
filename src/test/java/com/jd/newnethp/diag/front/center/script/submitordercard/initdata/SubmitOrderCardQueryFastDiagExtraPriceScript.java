package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpPlatformDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeQueryParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询极速虚拟医生相关平台服务费
 * 配置：
 * {
 *     "queryParamList": [
 *         {
 *             "extraType": "fullJob",
 *             "feeType": "platformFee"
 *         },
 *         {
 *             "extraType": "fastImage",
 *             "feeType": "platformFee"
 *         }
 *     ],
 *     "skuMapping": {
 *         "fullJob": {
 *             "doctorType": 61,
 *             "serviceType": 1,
 *             "businessType": 10,
 *             "sceneCode": "basic"
 *         },
 *         "fastImage": {
 *             "doctorType": 11,
 *             "serviceType": 1,
 *             "businessType": 3,
 *             "sceneCode": "basic"
 *         }
 *     }
 * }
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryFastDiagExtraPriceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryFastDiagExtraPriceScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String,Object> result = Maps.newConcurrentMap();
//        if(Objects.isNull(paramVal.getSkuId())){
//            return null;
//        }
        List<NethpPlatformDiagFeeItemParam> queryParamList = Lists.newArrayList();
        NethpPlatformDiagFeeItemParam n1 = new NethpPlatformDiagFeeItemParam();
        n1.setExtraType("fullJob");
        n1.setFeeType("platformFee");
        NethpPlatformDiagFeeItemParam n2 = new NethpPlatformDiagFeeItemParam();
        n2.setExtraType("fastImage");
        n2.setFeeType("platformFee");
        queryParamList.add(n1);
        queryParamList.add(n2);
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
        String userIdentity;
        if(Objects.nonNull(userBeneficialDTO)){
            userIdentity = "plus";
        } else {
            userIdentity = "user";
        }
        queryParamList.forEach(c->{
            c.setSecondDepartId(paramVal.getDepartmentCode());
            c.setUserIdentity(userIdentity);
        });
        NethpPlatformDiagFeeQueryParam nethpPlatformDiagFeeQueryParam = new NethpPlatformDiagFeeQueryParam();
        nethpPlatformDiagFeeQueryParam.setNethpPlatformDiagFeeItemParams(queryParamList);
        try{
            List<NethpPlatformDiagFeeDTO> nethpPlatformDiagFeeDTOS = doctorInfoSearchExportClientServiceRpc.queryPlatformDiagFeeInfo(nethpPlatformDiagFeeQueryParam);
            if(CollectionUtil.isEmpty(nethpPlatformDiagFeeDTOS)){
                return null;
            }
            Map<String,FrontNethpPlatformDiagFeeDTO> exMap = Maps.newHashMap();
            Map<String,String> exUuidMap = Maps.newHashMap();
            for(NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO : nethpPlatformDiagFeeDTOS){
                FrontNethpPlatformDiagFeeDTO frontFee = new FrontNethpPlatformDiagFeeDTO();
                if(Objects.isNull(nethpPlatformDiagFeeDTO.getPrice())){
                    continue;
                }
                BeanUtil.copyProperties(nethpPlatformDiagFeeDTO,frontFee);
                exMap.put(frontFee.getExtraType(),frontFee);
                exUuidMap.put(frontFee.getExtraType(),nethpPlatformDiagFeeDTO.getUniqueId());
            }
            result.put("fastDiagExtraPriceMap",exMap);
            result.put("fastDiagExtraPriceUuidMap",exUuidMap);
            return result;
        }catch (Exception e){
            logger.info("SubmitOrderCardQueryFastDiagExtraPriceScript->error",e);
        }
        return null;
    }
}
