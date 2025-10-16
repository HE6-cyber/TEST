package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpPlatformDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 查询推荐的定向医生的平台服务费
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryDirectedDoctorExtraPriceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryDirectedDoctorExtraPriceScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        ComponentExecuteParam executeParam = (ComponentExecuteParam)binding.getVariable("executeParam");
        Map<String,Object> result = Maps.newConcurrentMap();
        try{
            Map<String, Object> recommendDoctor = context.findContextVal("recommendDoctor",Map.class);
            if(Objects.isNull(recommendDoctor)){
                return null;
            }
            Long doctorId = Long.valueOf(recommendDoctor.get("doctorId").toString());
            NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("recommendDoctorInfo",NethpDoctorCombinedDTO.class);
            if(Objects.isNull(nethpDoctorCombinedDTO)){
                return null;
            }
            UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
            // 医生服务
            DoctorServiceBasicClientDTO doctorServiceBasicClientDTO = context.findContextVal("recommendDoctorService",DoctorServiceBasicClientDTO.class);
            if(Objects.isNull(doctorServiceBasicClientDTO)){
                return null;
            }
            String userIdentity;
            if(Objects.nonNull(userBeneficialDTO)){
                userIdentity = "plus";
            } else {
                userIdentity = "user";
            }
            DoctorServiceFeeParam doctorServiceFeeParam = new DoctorServiceFeeParam();
            List<DoctorServiceFeeItemParam> itemParams = Lists.newArrayList();
            DoctorServiceFeeItemParam item = new DoctorServiceFeeItemParam();
            item.setDoctorId(doctorId);
            item.setFeeType("platformFee");
            item.setExtraType("image");
            item.setUserIdentity(userIdentity);
            item.setSkuId(doctorServiceBasicClientDTO.getSkuId());
            itemParams.add(item);
            doctorServiceFeeParam.setDoctorServiceFeeItemParams(itemParams);
            List<NethpPlatformDiagFeeDTO> nethpPlatformDiagFeeDTOS = doctorInfoSearchExportClientServiceRpc.queryDoctorDiagFeeInfo(doctorServiceFeeParam);
            if(CollectionUtil.isEmpty(nethpPlatformDiagFeeDTOS)){
                return null;
            }

            NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO = nethpPlatformDiagFeeDTOS.get(0);
            if(Objects.isNull(nethpPlatformDiagFeeDTO.getPrice())){
                return null;
            }
            FrontNethpPlatformDiagFeeDTO frontNethpPlatformDiagFeeDTO = new FrontNethpPlatformDiagFeeDTO();
            frontNethpPlatformDiagFeeDTO.setDoctorId(item.getDoctorId());
            frontNethpPlatformDiagFeeDTO.setExtraType(nethpPlatformDiagFeeDTO.getExtraType());
            frontNethpPlatformDiagFeeDTO.setPrice(nethpPlatformDiagFeeDTO.getPrice());
            result.put("directedDoctorExtraPrice",frontNethpPlatformDiagFeeDTO);
            result.put("directedDoctorExtraUuid",nethpPlatformDiagFeeDTO.getUniqueId());
            return result;
        }catch (Exception e){
            logger.error("SubmitOrderCardQueryDirectedDoctorExtraPriceScript-> error",e);
        }
        return result;
    }
}
