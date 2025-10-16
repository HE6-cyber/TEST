//package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;
//
//import com.google.common.collect.Lists;
//import com.google.common.collect.Maps;
//import com.google.common.collect.Sets;
//import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
//import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
//import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
//import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.NethpDoctorTagRpc;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
//import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
//import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
//import groovy.lang.Binding;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import javax.annotation.Resource;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Set;
//
///**
// * 医生查询
// * @author zhangkai317
// * @data 2024年06月15日
// * 迁移至com.jd.newnethp.diag.front.center.service.script.submitordercard.initData.SubmitOrderCardQueryBlackDoctorScript
// */
//public class SubmitOrderCardQueryBlackDoctorScript extends SingletonScript {
//    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryBlackDoctorScript.class);
//
//    @Autowired
//    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
//    @Resource
//    private NethpDoctorTagRpc nethpDoctorTagRpc;
//
//    @Autowired
//    private DuccUtil duccUtil;
//
//    private static final List<Long> DOCTOR_DEPT_BLACK = Lists.newArrayList(0L);
//    private static final List<Integer> DOCTOR_LEVEL_BLACK = Lists.newArrayList(0);
//    @Override
//    public Object run(Binding binding) {
//        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
//        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
//        DoctorDiagDTO doctorDiag = context.findContextVal("doctorInfo",DoctorDiagDTO.class);
//        if(Objects.isNull(doctorDiag)){
//            return null;
//        }
//        Map<String,Object> result = Maps.newConcurrentMap();
//        Boolean hassed = duccUtil.hasUccConfigByValue(DuccResource.DEGRADATION_SWITCH_CONFIG, "append_doctor_black_list", String.valueOf(doctorDiag.getDoctorId()));
//        if(hassed || DOCTOR_DEPT_BLACK.contains(doctorDiag.getSecondDepartId())){
//            result.put("havaBlackDoctor",Boolean.TRUE);
//            return result;
//        }
//
//        DoctorSortScoreQueryClientParam doctorSortScoreQueryClientParam = new DoctorSortScoreQueryClientParam();
//        Set<Long> docIdSet = Sets.newHashSet();
//        docIdSet.add(doctorDiag.getDoctorId());
//        doctorSortScoreQueryClientParam.setDoctorIdSet(docIdSet);
//        doctorSortScoreQueryClientParam.setTenantId("JD8888");
//        doctorSortScoreQueryClientParam.setScoreType(21);
//        List<DoctorScoreInfoClientDTO> doctorScoreInfoClientDTOS = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(doctorSortScoreQueryClientParam);
//        if(Objects.nonNull(doctorScoreInfoClientDTOS)){
//            if(Objects.nonNull(doctorScoreInfoClientDTOS.get(0).getScore()) && DOCTOR_LEVEL_BLACK.contains(doctorScoreInfoClientDTOS.get(0).getScore().intValue())){
//                result.put("havaBlackDoctor",Boolean.TRUE);
//            }
//        }
////        NethpDoctorTagQueryParam nethpDoctorTagQueryParam = new NethpDoctorTagQueryParam();
////        Set<Long> doctorIds = Sets.newHashSet();
////        doctorIds.add(doctorDiag.getDoctorId());
////        nethpDoctorTagQueryParam.setDoctorIds(doctorIds);
////        try{
////            Map<Long, List<EntityTagRelationDTO>> tagMaps = nethpDoctorTagRpc.queryDoctorTagAggList(nethpDoctorTagQueryParam);
////            if(MapUtils.isEmpty(tagMaps)){
////                return null;
////            }
////            List<EntityTagRelationDTO> doctorInfoTags = tagMaps.get(Long.valueOf(doctorDiag.getDoctorId().toString()));
////            if (CollectionUtil.isNotEmpty(doctorInfoTags)){
////                for (EntityTagRelationDTO doctorInfoTag : doctorInfoTags) {
////                    if(Objects.nonNull(doctorInfoTag.getTagId()) && doctorInfoTag.getTagId().equals(1000000000000000000L)){
////                        result.put("havaBlackDoctor",Boolean.TRUE);
////                        break;
////                    }
////                }
////            }
////        }catch (Exception e){
////            logger.info("SubmitOrderCardQueryDoctorTagScript-->error,doctorId:{}",doctorDiag.getDoctorId(),e);
////        }
//        return result;
//    }
//}
