package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生主页挽留弹窗脚本
 * @author pengdeman
 */
public class FrontFassDoctorDetailPopupsScript extends SingletonScript {

    @Autowired
    private NethpAICenterRpc nethpAiCenterRpc;
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDoctorDetailPopupsScript->入参为={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("doctorId"))) {
            logger.error("FrontFassDoctorDetailPopupsScript->没有传医生id按不弹挽留弹窗处理！");
            return null;
        }
        DoctorSortScoreQueryClientParam param = new DoctorSortScoreQueryClientParam();
        param.setDoctorIdSet(new HashSet<>(Collections.singletonList(Long.parseLong(binding.getVariable("doctorId").toString()))));
        param.setScoreType(21);
        param.setTenantId(Objects.isNull(binding.getVariable("tenantId")) ? "JD8888" : binding.getVariable("tenantId").toString());
        List<DoctorScoreInfoClientDTO> doctorScoreInfos = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(param);
        if (CollectionUtils.isEmpty(doctorScoreInfos) || Objects.isNull(doctorScoreInfos.get(0)) || Objects.isNull(doctorScoreInfos.get(0).getScore())) {
            logger.info("FrontFassDoctorDetailPopupsScript->无等级不弹挽留弹窗!");
            return null;
        }
        PageTouchstoneResult pageTouchstoneResult = null;
        if (doctorScoreInfos.get(0).getScore() >= 5) {
            logger.info("FrontFassDoctorDetailPopupsScript->5~7级医生不弹挽留弹窗！");
            return null;
        } else if (doctorScoreInfos.get(0).getScore() <= 4 && doctorScoreInfos.get(0).getScore() >= 1) {
            pageTouchstoneResult = grayscaleService.pageTouchstone(binding.getVariable("doctorId").toString(), "doctorDetailpopupsGray", null, true);
            if (pageTouchstoneResult.getGrayscaleResultBool()) {
                logger.info("FrontFassDoctorDetailPopupsScript->命中test组不弹出挽留弹窗");
                return null;
            }
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("firstDepartmentId", binding.getVariable("firstDepartmentId"));
        paramMap.put("secondDepartmentId", binding.getVariable("secondDepartmentId"));
        paramMap.put("filterDocList", binding.getVariable("filterDocList"));
        String departmentName = Objects.isNull(paramMap.get("departmentName")) ? "该科室" : paramMap.get("departmentName").toString();
        //调用算法侧医生推荐接口
        String sceneCode = "docHomePageRetain";
        paramMap.put("useScene","docHomePageRetain");
        paramMap.put("filterFlag",1);
        paramMap.put("recommendCount", paramMap.get("recommendCount") == null ? 3 : paramMap.get("recommendCount"));
        paramMap.put("pin", Objects.isNull(paramMap.get("pin")) ? "" : paramMap.get("pin").toString());
        List<DoctorRecommendRankDTO> doctorRecommendRanks = nethpAiCenterRpc.doctorRecommend(sceneCode, paramMap);
        //获取到医生数据后进行查询主数据医生列表信息进行返回数据
        if(CollectionUtils.isEmpty(doctorRecommendRanks)){
            logger.error("FrontFassDoctorDetailPopupsScript -> 推荐接口数据为空！");
            return null;
        }
        List<Long> doctorIds = doctorRecommendRanks.stream().map(v -> Long.parseLong(v.getDoctorId())).collect(Collectors.toList());
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_DOCTOR_DETAIL_POP_RECOMMEND, "");
        if (StringUtils.isBlank(config)) {
            logger.error("FrontFassDoctorDetailPopupsScript -> 医生列表框架DUCC配置为空={}", DoctorListConfigConstants.DOCTOR_LIST_DOCTOR_DETAIL_POP_RECOMMEND);
            return null;
        }
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setPin(Objects.isNull(paramMap.get("pin")) ? null : paramMap.get("pin").toString());
        doctorListSearchSuppor.getParamContext().put("serviceGroupIdList", Lists.newArrayList(1));
        List<DoctorListItemDTO> doctorListItems = doctorListService.queryDoctorListFrame(config, doctorIds, null, doctorListSearchSuppor, null);

        List<DoctorListItemDTO> doctorLists = new ArrayList<>();
        doctorListItems.forEach(doctor -> {
            try {
                if (Objects.nonNull(doctor.getGoodAtInfo()) && Objects.nonNull(doctor.getGoodAtInfo().getDoctorGoodAt())) {
                    String goodAtInfo = doctor.getGoodAtInfo().getDoctorGoodAt().replaceAll("\"", "'").replaceAll("\n", "");
                    doctor.getGoodAtInfo().setDoctorGoodAt(goodAtInfo);
                }
                if(CollectionUtils.isNotEmpty(doctor.getServiceList())){
                    List<Services> servicesList = new ArrayList<>();
                    doctor.getServiceList().forEach(doctorServiceInfoClientDTO -> {
                        Services serviceInfo = new Services();
                        BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceInfoClientDTO.getServiceTypeId()) && BusinessTypeEnum.COMMON.getType().equals(doctorServiceInfoClientDTO.getBusinessTypeId())) {
                            serviceInfo.setSkuLinkUrl("https://m.healthjd.com/s/preInquiryNew?doctorId="+doctorServiceInfoClientDTO.getDoctorId()+"&inquiryGuideScene=68&serviceTypeId=1&skuId="+doctorServiceInfoClientDTO.getSkuId()+"&sourceId=1");
                        }
                        servicesList.add(serviceInfo);
                    });
                    doctor.setServiceList(servicesList);
                }

            } catch (Exception e) {
                logger.error("FrontFassDoctorDetailPopupsScript -> initData process goodAt error=", e);
            }
            doctorLists.add(doctor);
        });
        Map<String, Object> result = new HashMap<>();
        result.put("pageTouchstoneResult", pageTouchstoneResult);
        result.put("name", "医生详情页用户挽留弹窗");
        result.put("leftButtonText", "暂时离开");
        result.put("rightButtonText", "留下查看当前医生");
        result.put("mainTitle", "找更多"+departmentName+"医生");
        result.put("rsTraceId", doctorRecommendRanks.get(0).getTraceId());
        result.put("list", doctorLists);
        return result;
    }
}
