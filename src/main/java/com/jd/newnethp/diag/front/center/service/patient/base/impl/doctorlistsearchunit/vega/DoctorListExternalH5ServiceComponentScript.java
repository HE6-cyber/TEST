package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.vega;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表站外合作H5服务组件脚本
 * @author pengdeman
 * @date 2024-02-23 15:33
 */
public class DoctorListExternalH5ServiceComponentScript extends SingletonScript {

    @Autowired
    private BusinessSourceService businessSourceService;

    @Override
    public Object run(Binding binding) {

        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListExternalH5ServiceComponentScript doctorListItemDtos = {}", JsonUtil.toJSONString(doctorListItemDtos));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return null;
        }

        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListExternalH5ServiceComponentScript doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }
        String businessSource = null;
        if (Objects.nonNull(doctorListSearchSuppor) && Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam())
                && Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam().getBusinessSource())) {
            businessSource = doctorListSearchSuppor.getQueryDoctorListParam().getBusinessSource();
        }

        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (Objects.nonNull(binding.getVariable("doctorInfoMap"))) {
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorListExternalH5ServiceComponentScript doctorInfoMap = {}", JsonUtil.toJSONString(doctorInfoMap));
        }
        if (Objects.isNull(doctorInfoMap)) {
            return null;
        }

        Integer sourceId = 1;
        Map<String, Object> doctorServiceListConfig = new HashMap<>();
        if (Objects.nonNull(businessSource)) {
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(businessSource);
            Map<String, Object> businessSourceMappingInfo = businessSourceService.queryBusinessSourceMappingInfo(param);
            if (Objects.nonNull(businessSourceMappingInfo) && Objects.nonNull(businessSourceMappingInfo.get("sourceId"))) {
                sourceId = (Integer) businessSourceMappingInfo.get("sourceId");
            }
            if (Objects.nonNull(businessSourceMappingInfo) && Objects.nonNull(businessSourceMappingInfo.get("doctorServiceList"))) {
                doctorServiceListConfig = (Map<String, Object>) businessSourceMappingInfo.get("doctorServiceList");
            }
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
                continue;
            }
            List<DoctorServiceInfo> onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 8).collect(Collectors.toList());
            //新集合,放置过滤后的数据
            List<DoctorServiceInfo> filterServiceInfo = new ArrayList<>();
            List<DoctorServiceInfo> imgTextServiceFilter = onsellList.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());
            if (imgTextServiceFilter.size() > 1) {
                // 如果count == 2 ,就过滤出基础图文轮次服数据
                List<DoctorServiceInfo> sessionRoundService = imgTextServiceFilter.stream()
                        .filter(doctorServiceInfo -> doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 && Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(sessionRoundService)) {
                    DoctorServiceInfo doctorServiceInfo = sessionRoundService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                    doctorServiceInfo.setServiceTypeName("图文");
                    String key = new StringBuilder().append(doctorServiceInfo.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                            .append(doctorServiceInfo.getBusinessType()).append(FrontConstant.UNDER_LINE).append(doctorServiceInfo.getSceneCode()).toString();
                    Integer inquiryGuideScene = 74;
                    if (Objects.nonNull(doctorServiceListConfig.get(key))) {
                        Map<String, Object> z = (Map<String, Object>) doctorServiceListConfig.get(key);
                        if (Objects.nonNull(z.get("inquiryGuideScene"))) {
                            inquiryGuideScene = (Integer) z.get("inquiryGuideScene");
                        }
                    }
                    String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene="+inquiryGuideScene+"&doctorId="+doctorListItemDto.getDoctorId()+"&external_h5=true&sourceId="+sourceId+"&skuId="+doctorServiceInfo.getSkuId()+"&serviceTypeId=" + doctorServiceInfo.getServiceTypeId()+"&businessSource="+businessSource;
                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(imgTextServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = imgTextServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                doctorServiceInfo.setServiceTypeName("图文");
                String key = new StringBuilder().append(doctorServiceInfo.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                        .append(doctorServiceInfo.getBusinessType()).append(FrontConstant.UNDER_LINE).append(doctorServiceInfo.getSceneCode()).toString();
                Integer inquiryGuideScene = 74;
                if (Objects.nonNull(doctorServiceListConfig.get(key))) {
                    Map<String, Object> z = (Map<String, Object>) doctorServiceListConfig.get(key);
                    if (Objects.nonNull(z.get("inquiryGuideScene"))) {
                        inquiryGuideScene = (Integer) z.get("inquiryGuideScene");
                    }
                }
                String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene="+inquiryGuideScene+"&doctorId="+doctorListItemDto.getDoctorId()+"&external_h5=true&sourceId="+sourceId+"&skuId="+doctorServiceInfo.getSkuId()+"&serviceTypeId=" + doctorServiceInfo.getServiceTypeId()+"&businessSource="+businessSource;
                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListExternalH5ServiceComponentScript 图文服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            List<DoctorServiceInfo> phoneServiceFilter = onsellList.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 3 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "customTime") || Objects.equals(doctorServiceInfo.getSceneCode(), "basic")))).collect(Collectors.toList());
            if (phoneServiceFilter.size() > 1) {
                // 获取价格最低的电话服务
                List<DoctorServiceInfo> lowPriceService = phoneServiceFilter.stream().sorted(Comparator.comparing(DoctorServiceInfo::getJdPrice)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(lowPriceService)) {
                    DoctorServiceInfo doctorServiceInfo = lowPriceService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"起");
                    doctorServiceInfo.setServiceTypeName("电话");
                    String jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?id=" + doctorListItemDto.getDoctorId() + "&external_h5=true&sourceId=" + sourceId + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId()+"&businessSource="+businessSource;
                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(phoneServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = phoneServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"起");
                doctorServiceInfo.setServiceTypeName("电话");
                String jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?id=" + doctorListItemDto.getDoctorId() + "&external_h5=true&sourceId=" + sourceId + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId()+"&businessSource="+businessSource;
                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListExternalH5ServiceComponentScript 电话服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            // SEO列表算出服务最低价格
            List<DoctorServiceInfo> minPriceService = new ArrayList<>();
            minPriceService.addAll(onsellList.stream().filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList()));
            minPriceService.addAll(onsellList.stream().filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 2 && doctorServiceInfo.getBusinessType() == 0 && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "customTime")))).collect(Collectors.toList()));
            minPriceService.addAll(onsellList.stream().filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 3 && doctorServiceInfo.getBusinessType() == 0 && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "customTime")))).collect(Collectors.toList()));
            minPriceService.addAll(onsellList.stream().filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && (doctorServiceInfo.getBusinessType() == 8 || doctorServiceInfo.getBusinessType() == 13))).collect(Collectors.toList()));
            minPriceService.sort(Comparator.comparing(DoctorServiceInfo::getCurrentPrice));
            if (CollectionUtil.isNotEmpty(minPriceService) && Objects.nonNull(minPriceService.get(0)) && Objects.nonNull(minPriceService.get(0).getCurrentPrice())) {
                if (Objects.isNull(doctorListItemDto.getPriceDiscountsVolunteerDiag())) {
                    PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = new PriceDiscountsVolunteerDiagDTO();
                    priceDiscountsVolunteerDiag.setServiceMinPrice(minPriceService.get(0).getCurrentPrice().stripTrailingZeros().toPlainString());
                    doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
                }
            }
            if (CollectionUtil.isNotEmpty(filterServiceInfo)) {
                Map<String, Object> map = new HashMap<>();
                map.put("showServiceInfo", filterServiceInfo.size() > 2 ? filterServiceInfo.subList(0, 2) : filterServiceInfo);
                logger.info("DoctorListExternalH5ServiceComponentScript filterServiceInfo={}", JsonUtil.toJSONString(map));
                doctorListItemDto.setExtendInfo(map);
            }
        }
        return null;
    }
}
