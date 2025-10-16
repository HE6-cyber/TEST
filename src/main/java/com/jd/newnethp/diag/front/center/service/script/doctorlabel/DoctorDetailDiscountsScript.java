package com.jd.newnethp.diag.front.center.service.script.doctorlabel;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.CouponRightDTO;
import com.jd.medicine.inventory.export.param.CouponRightQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.NethpDoctorResourceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.NethpDoctorResourceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

/**
 * 新人医生入驻标签、推荐语脚本
 */
public class DoctorDetailDiscountsScript extends SingletonScript {
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    //新入驻医生折扣标签
    private boolean hasDiscountLabel = false;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailDiscountsScript->run,binding={}",JsonUtil.toJSONString(binding));
        Map param = binding.getVariables();
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) param.get("doctorDetailResponse");
        List<DoctorListItemDTO> doctorItemList = (List<DoctorListItemDTO>) param.get("doctorItemList");
        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) param.get("doctorInfoMap");
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");

        //医生主页
        if (Objects.nonNull(doctorDetailResponse) && Objects.nonNull(doctorInfoDetailClientDTO) && CollectionUtil.isNotEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())){
            DoctorSortScoreQueryClientParam doctorSortScoreQueryClientParam = new DoctorSortScoreQueryClientParam();
            doctorSortScoreQueryClientParam.setDoctorIdSet(new HashSet<>(Arrays.asList(doctorInfoDetailClientDTO.getDoctorId())));
            doctorSortScoreQueryClientParam.setScoreType(21);
            doctorSortScoreQueryClientParam.setTenantId(doctorInfoDetailClientDTO.getTenantId());
            List<DoctorScoreInfoClientDTO> doctorScoreInfos = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(doctorSortScoreQueryClientParam);
            List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTOS = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
            //视频门诊优惠券
//            CouponRightQueryParam couponRightQueryParam = new CouponRightQueryParam();
//            QueryDoctorDetailParam requestParam = (QueryDoctorDetailParam) param.get("requestParam");
//            Boolean isShowCoupon = false;
//            //视频门诊优惠券满减金额
//            BigDecimal discountAmount = null;
//            if(Objects.nonNull(requestParam)){
//                try {
//                    couponRightQueryParam.setActivityTypeId(99);
//                    couponRightQueryParam.setUserPin(requestParam.getPin());
//                    List<CouponRightDTO> couponRightDTOS = deductionInfoRpc.queryCouponRights(couponRightQueryParam);
//                    if(CollectionUtil.isNotEmpty(couponRightDTOS)) {
//                        for (CouponRightDTO couponRightDTO : couponRightDTOS){
//                            if(Objects.nonNull(couponRightDTO) && couponRightDTO.getCpuponStatus() == 1
//                                    && couponRightDTO.getCouponBeginTime().compareTo(new Date()) < 0 && couponRightDTO.getCouponEndTime().compareTo(new Date()) > 0){
//                                discountAmount = couponRightDTO.getDiscountAmount();
//                                break;
//                            }
//                        }
//                    }
//                }catch (Exception e){
//                    Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
//                            String.format("医生主页视频门诊服务，查找优惠券出错！ logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
//                    logger.error("DoctorDetailDiscountsScript->run,查询优惠券失败！",e);
//                }
//            }
            doctorDetailResponse.setHaveFeedbackInfo(true);
            if(doctorScoreInfos == null || doctorScoreInfos.isEmpty() ){
                return null;
            }
            if (Objects.nonNull(doctorScoreInfos.get(0))) {
                doctorScoreInfos.get(0).getScore();
                //1-4级：展示数据行，不考虑单量，不考虑推荐语/新入驻标，不开启折扣标签
                if(doctorScoreInfos.get(0).getScore() < 5){
                    return null;
                }
            }

            //医生入驻时间小于30天，接诊量小于等于10，不展示feedback楼层，展示ai推荐语
            if(Objects.nonNull(doctorInfoDetailClientDTO) && new Date().compareTo(DateUtil.addDays(doctorInfoDetailClientDTO.getCreatedTime(),30)) < 0
                    && (Objects.isNull(doctorInfoDetailClientDTO.getReceivePatientNum()) || doctorInfoDetailClientDTO.getReceivePatientNum() <= 10)){
                DoctorServiceDataDTO doctorServiceDataDTO = buildDoctorRecommendContext(doctorDetailResponse.getDoctorId(),doctorDetailResponse.getDoctorPin());
                if(Objects.nonNull(doctorServiceDataDTO)){
                    doctorDetailResponse.setHaveFeedbackInfo(false);
                    doctorDetailResponse.setRecommendContext(doctorServiceDataDTO);
                }
            }
            for (DoctorServiceInfoClientDTO dto : doctorServiceInfoClientDTOS){
//                if(Objects.nonNull(discountAmount) && dto.getServiceTypeId() == 2 && dto.getBusinessTypeId() == 35 && "videoScheduleDiag".equals(dto.getSceneCode())){
//                    doctorDetailResponse.setNewDoctorVideoCoupon(videoCouponBuild(discountAmount));
//                }
                if(hasDiscountLabel && Objects.nonNull(dto) && Objects.nonNull(dto.getOpenDiscount()) && dto.getOpenDiscount() == 1){
                    doctorDetailResponse.setNewDoctorLabel(labelBuild());
                    break;
                }
            }
        }
        //医生列表
        if (CollectionUtil.isNotEmpty(doctorItemList) && MapUtils.isNotEmpty(doctorInfoMap)){
            for (DoctorListItemDTO itemDTO : doctorItemList) {
                if(Objects.isNull(itemDTO.getDoctorId())){
                    continue;
                }
                DoctorDetailInfoDTO doctorDetailInfoDTO = doctorInfoMap.get(itemDTO.getDoctorId());
                if(Objects.isNull(doctorDetailInfoDTO)){
                    continue;
                }
                itemDTO.setHaveFeedbackInfo(true);
                DoctorSortScoreQueryClientParam doctorSortScoreQueryClientParam = new DoctorSortScoreQueryClientParam();
                doctorSortScoreQueryClientParam.setDoctorIdSet(new HashSet<>(Arrays.asList(itemDTO.getDoctorId())));
                doctorSortScoreQueryClientParam.setScoreType(21);
                String tenantId = StringUtil.isEmpty(doctorDetailInfoDTO.getTenantId()) ? "JD8888" : doctorDetailInfoDTO.getTenantId();
                doctorSortScoreQueryClientParam.setTenantId(tenantId);
                List<DoctorScoreInfoClientDTO> doctorScoreInfos = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(doctorSortScoreQueryClientParam);
                if(doctorScoreInfos == null || doctorScoreInfos.isEmpty()){
                    continue;
                }
                if (Objects.nonNull(doctorScoreInfos.get(0))) {
                    doctorScoreInfos.get(0).getScore();
                    //1-4级：展示数据行，不考虑单量，不考虑推荐语/新入驻标，不开启折扣标签
                    if(doctorScoreInfos.get(0).getScore() < 5){
                        continue;
                    }
                }
                //医生入驻时间小于30天，接诊量小于等于10，不展示feedback楼层，展示ai推荐语
                if(new Date().compareTo(DateUtil.addDays(doctorDetailInfoDTO.getCreatedTime(),30)) < 0 && (Objects.isNull(doctorDetailInfoDTO.getReceivePatientNum()) || doctorDetailInfoDTO.getReceivePatientNum() <= 10)){
                    DoctorServiceDataDTO doctorServiceDataDTO = buildDoctorRecommendContext(doctorDetailInfoDTO.getDoctorId(),doctorDetailInfoDTO.getDoctorPin());
                    if(Objects.nonNull(doctorServiceDataDTO)){
                        itemDTO.setHaveFeedbackInfo(false);
                        itemDTO.setRecommendContext(doctorServiceDataDTO);
                    }
                }
                //开启折扣开关，展示折扣标签
                if(hasDiscountLabel && Objects.nonNull(doctorDetailInfoDTO.getHaveDiscount()) && doctorDetailInfoDTO.getHaveDiscount()){
                    itemDTO.setNewDoctorLabel(labelBuild());
                }
            }
        }
        return null;
    }

    /**
     * 新人标签构造
     * @return
     */
    private Map labelBuild(){
        Map label = new HashMap<>();
        label.put("labelPre","新入驻专家");
        label.put("label","限时8折");
        return label;
    }
//    /**
//     * 新人标签构造
//     * @return
//     */
//    private Map videoCouponBuild(BigDecimal discountAmount){
//        Map label = new HashMap<>();
//        label.put("labelPre","视频新人");
//        label.put("label","立减"+discountAmount.stripTrailingZeros().toPlainString());
//        return label;
//    }

    /**
     * 设置AI推荐语
     */
    private DoctorServiceDataDTO buildDoctorRecommendContext(Long doctorId,String doctorPin){
        NethpDoctorResourceQueryClientParam param = new NethpDoctorResourceQueryClientParam();
        param.setDocId(doctorId);
        param.setPin(doctorPin);
        param.setType(13);
        List<NethpDoctorResourceClientDTO> nethpDoctorResourceClientDTOS = doctorSearchRpc.queryDoctorResource(param);
        DoctorServiceDataDTO doctorServiceDataDTO = new DoctorServiceDataDTO();
        if(CollectionUtil.isNotEmpty(nethpDoctorResourceClientDTOS)){
            for (NethpDoctorResourceClientDTO nethpDoctorResourceClientDTO : nethpDoctorResourceClientDTOS){
                if(nethpDoctorResourceClientDTO.getType() != null && nethpDoctorResourceClientDTO.getType() == 13){
                    if(StringUtil.isNotBlank(nethpDoctorResourceClientDTO.getResource())){
                        String content = nethpDoctorResourceClientDTO.getResource();
                        doctorServiceDataDTO.setTitle("https://img12.360buyimg.com/imagetools/jfs/t1/156083/5/49774/2944/67178db4Fec16cbbd/bff5a093019e9395.png");
                        doctorServiceDataDTO.setContent(content);
                        return doctorServiceDataDTO;
                    }
                }
            }
        }
        return doctorServiceDataDTO;
    }
}
