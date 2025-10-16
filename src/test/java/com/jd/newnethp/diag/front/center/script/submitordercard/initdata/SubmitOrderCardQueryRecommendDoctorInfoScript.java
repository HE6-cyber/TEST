package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.SimpleSchedulePlanCacheDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 查询推荐医生及其服务信息
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorInfoScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorInfoScript.class);
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String, Object> recommendDoctor = context.findContextVal("recommendDoctor",Map.class);
        SimpleSchedulePlanCacheDTO recommendVideoDoctor = context.findContextVal("recommendVideoDoctor",SimpleSchedulePlanCacheDTO.class);
        if(Objects.isNull(recommendDoctor) && Objects.isNull(recommendVideoDoctor)){
            return null;
        }

        Map<String,Object> result = Maps.newConcurrentMap();
        DoctorBatchClientParam doctorBatchClientParam = new DoctorBatchClientParam();
        Set<Long> doctorIds = Sets.newHashSet();
        // 推荐的图文医生Id
        Long recommendGraphicsDoctorId = null;
        if(Objects.nonNull(recommendDoctor)){
            recommendGraphicsDoctorId = Long.valueOf(recommendDoctor.get("doctorId").toString());
            doctorIds.add(recommendGraphicsDoctorId);
        }
        // 推荐的视频门诊医生Id
        Long recommendVideoDoctorId = null;
        if(Objects.nonNull(recommendVideoDoctor)){
            recommendVideoDoctorId = recommendVideoDoctor.getDoctorId();
            doctorIds.add(recommendVideoDoctorId);
        }
        doctorBatchClientParam.setDoctorIdSet(doctorIds);
        doctorBatchClientParam.setSearchSkuService(true);
        doctorBatchClientParam.setQueryType("11");
        doctorBatchClientParam.setTenantId(StringUtil.isNotBlank(paramVal.getTenantType()) ? paramVal.getTenantType() : "JD8888");
        List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(doctorBatchClientParam);

        if(CollectionUtil.isEmpty(nethpDoctorCombinedDTOS)){
            return null;
        }
        for(NethpDoctorCombinedDTO nethpDoctorCombinedDTO : nethpDoctorCombinedDTOS){
            List<DoctorServiceBasicClientDTO> doctorSkuDTOList = nethpDoctorCombinedDTO.getDoctorSkuDTOList();
            if(CollectionUtil.isEmpty(doctorSkuDTOList)){
                continue;
            }
            Map<String,DoctorServiceBasicClientDTO> doctorServiceMap = doctorSkuDTOList.stream().filter(doc->Objects.equals(doc.getOnSellStatus(),8)).collect(Collectors.toMap(sku -> sku.getServiceType() + "_" + sku.getBusinessType() + "_" + sku.getSceneCode(), Function.identity(),(k1,k2)->k1));
            if(MapUtils.isEmpty(doctorServiceMap)){
                continue;
            }
            // 图文服务的医生推荐
            if(Objects.equals(nethpDoctorCombinedDTO.getDocId(),recommendGraphicsDoctorId)){
                DoctorServiceBasicClientDTO doctorServiceBasicClientDTO;
                if(doctorServiceMap.containsKey("1_0_sessionRound")){
                    doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_sessionRound");
                    logger.info("SubmitOrderCardQueryDoctorInfoScript-->recommendGraphicsDoctor->1_0_sessionRound");
                }else if(doctorServiceMap.containsKey("1_0_basic")){
                    logger.info("SubmitOrderCardQueryDoctorInfoScript-->recommendGraphicsDoctor->1_0_basic");
                    doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_basic");
                }else {
                    // 都没匹配到直接返回空
                    logger.info("SubmitOrderCardQueryDoctorInfoScript-->doctorService->null");
                    continue;
                }
//                Long skuId = paramVal.getSkuId();
//                if(Objects.nonNull(skuId) && !Objects.equals(skuId,doctorServiceBasicClientDTO.getSkuId())){
//                    continue;
//                }
                result.put("recommendDoctorInfo",nethpDoctorCombinedDTO);
                result.put("recommendDoctorService",doctorServiceBasicClientDTO);
            }
            // 视频门诊服务的医生推荐
            if(Objects.equals(nethpDoctorCombinedDTO.getDocId(),recommendVideoDoctorId)){
                DoctorServiceBasicClientDTO doctorServiceBasicClientDTO;
                if(doctorServiceMap.containsKey("2_35_videoScheduleDiag")){
                    doctorServiceBasicClientDTO = doctorServiceMap.get("2_35_videoScheduleDiag");
                    logger.info("SubmitOrderCardQueryDoctorInfoScript-->recommendVideoDoctor->2_35_videoScheduleDiag");
                }else {
                    // 都没匹配到直接返回空
                    logger.info("SubmitOrderCardQueryDoctorInfoScript-->recommendVideoDoctor->null");
                    continue;
                }
//                Long skuId = paramVal.getSkuId();
//                if(Objects.nonNull(skuId) && !Objects.equals(skuId,doctorServiceBasicClientDTO.getSkuId())){
//                    continue;
//                }
                result.put("recommendVideoDoctorInfo",nethpDoctorCombinedDTO);
                result.put("recommendVideoDoctorService",doctorServiceBasicClientDTO);
            }
            nethpDoctorCombinedDTO.setDoctorSkuDTOList(null);
        }
//        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = nethpDoctorCombinedDTOS.get(0);
//        List<DoctorServiceBasicClientDTO> doctorSkuDTOList = nethpDoctorCombinedDTO.getDoctorSkuDTOList();
//        if(CollectionUtil.isEmpty(doctorSkuDTOList)){
//            return null;
//        }
//        List<DoctorServiceBasicClientDTO> upList = doctorSkuDTOList.stream().filter(doc->Objects.equals(doc.getOnSellStatus(),8)).collect(Collectors.toList());
//        if(CollectionUtil.isEmpty(upList)){
//            return null;
//        }
//        Map<String,DoctorServiceBasicClientDTO> doctorServiceMap = Maps.newHashMap();
//        for(DoctorServiceBasicClientDTO doc : upList){
//            doctorServiceMap.put(doc.getServiceType() + "_"+ doc.getBusinessType() + "_" + doc.getSceneCode(),doc);
//        }
//        DoctorServiceBasicClientDTO doctorServiceBasicClientDTO;
//        if(doctorServiceMap.containsKey("1_0_sessionRound")){
//            doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_sessionRound");
//            logger.info("SubmitOrderCardQueryDoctorInfoScript-->doctorService->1_0_sessionRound");
//        }else if(doctorServiceMap.containsKey("1_0_basic")){
//            logger.info("SubmitOrderCardQueryDoctorInfoScript-->doctorService->1_0_basic");
//            doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_basic");
//        }else {
//            // 都没匹配到直接返回空
//            logger.info("SubmitOrderCardQueryDoctorInfoScript-->doctorService->null");
//            return null;
//        }
//        Long skuId = paramVal.getSkuId();
//        if(Objects.nonNull(skuId) && !Objects.equals(skuId,doctorServiceBasicClientDTO.getSkuId())){
//            return null;
//        }
//        nethpDoctorCombinedDTO.setDoctorSkuDTOList(null);
//        result.put("recommendDoctorInfo",nethpDoctorCombinedDTO);
//        result.put("recommendDoctorService",doctorServiceBasicClientDTO);
        return result;
    }
}
