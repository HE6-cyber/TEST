package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorServiceInfoForSearchDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生服务列表信息构建组件【第六层】
 * 该组件已过时，请使用最新服务组件
 *
 * @author pengdeman
 * @date 2021-04-08 10:58
 */
@Slf4j
@Component("floor6")
@Deprecated
public class DoctorServiceInfoServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Resource
    private ActivityService activityService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor6_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        try {
            log.info("DoctorServiceInfoServiceUnitImpl -> buildDoctorListInfo -> doctorInfoDtoMap:{}",JsonUtil.toJSONString(doctorInfoDtoMap));
            if (MapUtils.isNotEmpty(doctorInfoDtoMap)) {
                // 获取医生对应的活动信息
                List<Long> doctorIds = doctorInfoDtoMap.values().stream().map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
                Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

                for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {

                    DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
                    if (Objects.isNull(doctorInfoDto)) {
                        continue;
                    }

                    PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.isNull(doctorListItemDto.getPriceDiscountsVolunteerDiag()) ?
                            new PriceDiscountsVolunteerDiagDTO() : doctorListItemDto.getPriceDiscountsVolunteerDiag();
                    List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList = new LinkedList<>();

                    buildVolunteerDiag(priceDiscountsVolunteerDiag, doctorServiceInfoList, doctorInfoDto, activityMap, doctorListSearchSuppor, doctorListItemDto);

                    Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);

                    List<DoctorServiceInfoForSearchDTO> sortDoctorServices = Lists.newLinkedList();
                    processDoctorServiceSort(sortDoctorServices, doctorServiceInfoList, floor6Config);

                    log.debug("DoctorServiceInfoServiceUnitImpl -> buildDoctorListInfo -> sortDoctorServices:{}", JsonUtil.toJSONString(sortDoctorServices));

                    //小程序不展示视频问诊服务
                    if (DiagChannelEnum.SCX.getChannel().equals(doctorListSearchSuppor.getChannel())) {
                        sortDoctorServices = sortDoctorServices.stream().filter(service -> service.getServiceTypeId() != 2).collect(Collectors.toList());
                    }

                    //构建服务信息
                    DoctorServiceInfoDTO doctorServiceInfoDto = new DoctorServiceInfoDTO();
                    List<String> doctorServices = sortDoctorServices.stream().map(DoctorServiceInfoForSearchDTO::getServiceTypeName).collect(Collectors.toList());

                    String familyServiceName = null;
                    String doctorTeamServiceName = null;
                    if (MapUtils.isNotEmpty(floor6Config)) {
                        familyServiceName = Objects.isNull(floor6Config.get(DuccConstant.FLOOR6_FAMILY_SERVICE_NAME)) ? null : floor6Config.get(DuccConstant.FLOOR6_FAMILY_SERVICE_NAME).toString();
                        doctorTeamServiceName = Objects.isNull(floor6Config.get(DuccConstant.FLOOR6_DOCTOR_TEAM_SERVICE_NAME)) ? null : floor6Config.get(DuccConstant.FLOOR6_DOCTOR_TEAM_SERVICE_NAME).toString();
                    }
                    if (Objects.nonNull(doctorInfoDto.getHaveDoctorTeamService()) && doctorInfoDto.getHaveDoctorTeamService()) {
                        doctorServices.add(Objects.isNull(doctorTeamServiceName) ? "团队问诊" : doctorTeamServiceName);
                    }
                    if (Objects.nonNull(doctorInfoDto.getHaveFamilyService()) && doctorInfoDto.getHaveFamilyService()) {
                        doctorServices.add(Objects.isNull(familyServiceName) ? "私人医生" : familyServiceName);
                    }
                    doctorServiceInfoDto.setDoctorServiceInfoList(doctorServices);
                    doctorListItemDto.setDoctorServiceInfo(doctorServiceInfoDto);
                }
            }
        } catch (Exception e) {
            log.error("DoctorServiceInfoServiceUnitImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor6", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            log.info("DoctorServiceInfoServiceUnitImpl -> componentExecute -> detailInfoMap:{}",JsonUtil.toJSONString(detailInfoMap));
            if (MapUtils.isNotEmpty(detailInfoMap)) {
                // 获取医生对应的活动信息
                List<Long> doctorIds = detailInfoMap.values().stream().map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
                Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

                for (DoctorListItemDTO doctorListItemDto : doctorItemList) {

                    DoctorDetailInfoDTO doctorInfoDto = detailInfoMap.get(doctorListItemDto.getDoctorId());
                    if (Objects.isNull(doctorInfoDto)) {
                        continue;
                    }

                    PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.isNull(doctorListItemDto.getPriceDiscountsVolunteerDiag()) ?
                            new PriceDiscountsVolunteerDiagDTO() : doctorListItemDto.getPriceDiscountsVolunteerDiag();
                    List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList = new LinkedList<>();

                    this.buildVolunteerDiagNew(priceDiscountsVolunteerDiag, doctorServiceInfoList, doctorInfoDto, activityMap, doctorListSearchSuppor, doctorListItemDto);

                    Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);

                    List<DoctorServiceInfoForSearchDTO> sortDoctorServices = Lists.newLinkedList();
                    processDoctorServiceSort(sortDoctorServices, doctorServiceInfoList, floor6Config);

                    log.debug("DoctorServiceInfoServiceUnitImpl -> componentExecute -> sortDoctorServices:{}", JsonUtil.toJSONString(sortDoctorServices));

                    //小程序不展示视频问诊服务
                    if (DiagChannelEnum.SCX.getChannel().equals(doctorListSearchSuppor.getChannel())) {
                        sortDoctorServices = sortDoctorServices.stream().filter(service -> service.getServiceTypeId() != 2).collect(Collectors.toList());
                    }

                    //构建服务信息
                    DoctorServiceInfoDTO doctorServiceInfoDto = new DoctorServiceInfoDTO();
                    List<String> doctorServices = sortDoctorServices.stream().map(DoctorServiceInfoForSearchDTO::getServiceTypeName).collect(Collectors.toList());

                    String familyServiceName = null;
                    String doctorTeamServiceName = null;
                    if (MapUtils.isNotEmpty(floor6Config)) {
                        familyServiceName = Objects.isNull(floor6Config.get(DuccConstant.FLOOR6_FAMILY_SERVICE_NAME)) ? null : floor6Config.get(DuccConstant.FLOOR6_FAMILY_SERVICE_NAME).toString();
                        doctorTeamServiceName = Objects.isNull(floor6Config.get(DuccConstant.FLOOR6_DOCTOR_TEAM_SERVICE_NAME)) ? null : floor6Config.get(DuccConstant.FLOOR6_DOCTOR_TEAM_SERVICE_NAME).toString();
                    }
                    if (Objects.nonNull(doctorInfoDto.getHaveDoctorTeamService()) && doctorInfoDto.getHaveDoctorTeamService()) {
                        doctorServices.add(Objects.isNull(doctorTeamServiceName) ? "团队问诊" : doctorTeamServiceName);
                    }
                    if (Objects.nonNull(doctorInfoDto.getHaveFamilyService()) && doctorInfoDto.getHaveFamilyService()) {
                        doctorServices.add(Objects.isNull(familyServiceName) ? "私人医生" : familyServiceName);
                    }
                    doctorServiceInfoDto.setDoctorServiceInfoList(doctorServices);
                    doctorListItemDto.setDoctorServiceInfo(doctorServiceInfoDto);
                }
            }
        } catch (Exception e) {
            log.error("DoctorServiceInfoServiceUnitImpl -> componentExecute -> error:", e);
        }
    }

    private void buildVolunteerDiagNew(PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag, List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList, DoctorDetailInfoDTO doctorInfoDto,
                                       Map<String, ActivitySkuDTO> activityMap, DoctorListSearchSupportDTO doctorListSearchSuppor, DoctorListItemDTO doctorListItemDto) {
        AtomicReference<Integer> remainingNum = new AtomicReference<>(0);

        if (Objects.nonNull(doctorInfoDto.getDoctorServiceInfoList())) {
            doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                DoctorServiceInfoForSearchDTO doctorServiceInfo = new DoctorServiceInfoForSearchDTO();
                BeanUtil.copyProperties(doctorServiceInfoDto, doctorServiceInfo);
                //从map中获取医生SKU对应的活动信息
                ActivitySkuDTO activitySku = activityMap.get(doctorInfoDto.getDoctorId() + "-" + doctorServiceInfo.getSkuId());

                if (Objects.nonNull(activitySku)) {
                    remainingNum.updateAndGet(v -> v + activitySku.getRemainingNum());
                    priceDiscountsVolunteerDiag.setVolunteerDiag(true);
                    //如果活动剩余名额大于0，设置该服务实时价格为活动价,否则设置为京东价
                    doctorServiceInfo.setCurrentPrice(activitySku.getRemainingNum() > 0 ? activitySku.getActivityPrice() : doctorServiceInfo.getJdPrice());
                }
                doctorServiceInfoList.add(doctorServiceInfo);
            });
            log.debug("DoctorServiceInfoServiceUnitImpl -> buildDoctorListInfo -> buildVolunteerDiag, doctorName:{}, doctorServiceInfoList:{}", doctorInfoDto.getDoctorName(), JsonUtil.toJSONString(doctorServiceInfoList));

            //构建义诊、价格信息
            String serviceMinPriceStr;
            List<BigDecimal> servicePrices = doctorServiceInfoList.stream().map(DoctorServiceInfoForSearchDTO::getJdPrice).collect(Collectors.toList());
            if (doctorInfoDto.getHaveFamilyService() && Objects.nonNull(doctorInfoDto.getFamilyServiceMinPrice())) {
                servicePrices.add(doctorInfoDto.getFamilyServiceMinPrice());
            }
            if (doctorInfoDto.getHaveDoctorTeamService() && Objects.nonNull(doctorInfoDto.getDoctorTeamServiceMinPrice())) {
                servicePrices.add(doctorInfoDto.getDoctorTeamServiceMinPrice());
            }
            BigDecimal serviceMinPrice = servicePrices.stream().filter(price -> Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) >= 0).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            BigDecimal fractionalPart = serviceMinPrice.divideAndRemainder(BigDecimal.valueOf(1))[1];
            if (fractionalPart.compareTo(BigDecimal.ZERO) > 0) {
                serviceMinPrice = serviceMinPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
            }
            BigDecimal divideResult = serviceMinPrice.divide(BigDecimal.valueOf(10000), BigDecimal.ROUND_HALF_DOWN);
            if (divideResult.compareTo(BigDecimal.valueOf(1)) > 0) {
                serviceMinPriceStr = "￥"+divideResult.setScale(1, BigDecimal.ROUND_HALF_UP)+"万起";
            } else {
                serviceMinPriceStr = "￥"+serviceMinPrice.stripTrailingZeros().toPlainString()+"起";
            }

            priceDiscountsVolunteerDiag.setActivityRemainingNum(remainingNum.get());
            if (Objects.nonNull(priceDiscountsVolunteerDiag.getVolunteerDiag()) && priceDiscountsVolunteerDiag.getVolunteerDiag()) {
                priceDiscountsVolunteerDiag.setServiceMinPrice("￥0起");
            } else {
                priceDiscountsVolunteerDiag.setServiceMinPrice(serviceMinPriceStr);
            }

            //由于第七层的部分信息需要在此组件生成，所以先判断显示配置中是否包含最后一层显示配置，有的话再set对象
            if (Objects.nonNull(doctorListSearchSuppor) && CollectionUtils.isNotEmpty(doctorListSearchSuppor.getDoctorModuleList())
                    && doctorListSearchSuppor.getDoctorModuleList().contains(DuccConstant.FLOOR7_CONFIG_KEY)) {
                doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
            }
        }
    }

    /**
     * 处理医生服务前端排序和替换服务名称
     *
     * @param sortDoctorServices 排序后的医生服务列表容器
     * @param doctorServiceInfoList  医生服务列表信息
     */
    private void processDoctorServiceSort(List<DoctorServiceInfoForSearchDTO> sortDoctorServices,
                                          List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList,
                                          Map<String, Object> floor6Config) {
        Map<String, DoctorServiceInfoForSearchDTO> doctorServiceMap = doctorServiceInfoList.stream().collect(Collectors.toMap(service -> service.getServiceTypeId()+"-"+service.getBusinessType(), Function.identity(), (key1, key2) -> key2));

        if (MapUtils.isNotEmpty(floor6Config)) {
            Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) floor6Config.get(DuccConstant.FLOOR6_DOCTOR_SERVICE_INFO);
            if (MapUtils.isNotEmpty(doctorServiceConfig)) {

                Map<String, Map<String, Object>> sortResult = new LinkedHashMap<>();
                doctorServiceConfig.entrySet().stream().sorted((Comparator.comparing(o -> o.getValue().get("sort").toString()))).forEach(entry -> sortResult.put(entry.getKey(), entry.getValue()));

                sortResult.forEach((k, v) -> {
                    if (Objects.nonNull(doctorServiceMap.get(k))) {
                        DoctorServiceInfoForSearchDTO doctorServiceInfo = doctorServiceMap.get(k);
                        Map<String, Object> serviceInfo = JsonUtil.parseObject(v.toString(), Map.class);
                        if (MapUtils.isNotEmpty(serviceInfo) && Objects.nonNull(serviceInfo.get(DuccConstant.FLOOR6_SERVICE_NAME))) {
                            doctorServiceInfo.setServiceTypeName(serviceInfo.get(DuccConstant.FLOOR6_SERVICE_NAME).toString());
                        }
                        sortDoctorServices.add(doctorServiceInfo);
                    }
                });
            }
        }
    }

    /**
     * 义诊信息构建
     *
     * @param priceDiscountsVolunteerDiag 义诊信息对象
     * @param doctorServiceInfoList 医生服务列表容器
     */
    private void buildVolunteerDiag(PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag,
                                    List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList, DoctorInfoDTO doctorInfoDto,
                                    Map<String, ActivitySkuDTO> activityMap, DoctorListSearchSupportDTO doctorListSearchSuppor,
                                    DoctorListItemDTO doctorListItemDto) {

        AtomicReference<Integer> remainingNum = new AtomicReference<>(0);

        if (Objects.nonNull(doctorInfoDto.getDoctorServiceInfoList())) {
            doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                DoctorServiceInfoForSearchDTO doctorServiceInfo = new DoctorServiceInfoForSearchDTO();
                BeanUtil.copyProperties(doctorServiceInfoDto, doctorServiceInfo);
                //从map中获取医生SKU对应的活动信息
                ActivitySkuDTO activitySku = activityMap.get(doctorInfoDto.getDoctorId() + "-" + doctorServiceInfo.getSkuId());

                if (Objects.nonNull(activitySku)) {
                    remainingNum.updateAndGet(v -> v + activitySku.getRemainingNum());
                    priceDiscountsVolunteerDiag.setVolunteerDiag(true);
                    //如果活动剩余名额大于0，设置该服务实时价格为活动价,否则设置为京东价
                    doctorServiceInfo.setCurrentPrice(activitySku.getRemainingNum() > 0 ? activitySku.getActivityPrice() : doctorServiceInfo.getJdPrice());
                }
                doctorServiceInfoList.add(doctorServiceInfo);
            });
            log.debug("DoctorServiceInfoServiceUnitImpl -> buildDoctorListInfo -> buildVolunteerDiag, doctorName:{}, doctorServiceInfoList:{}", doctorInfoDto.getDoctorName(), JsonUtil.toJSONString(doctorServiceInfoList));

            //构建义诊、价格信息
            String serviceMinPriceStr;
            List<BigDecimal> servicePrices = doctorServiceInfoList.stream().map(DoctorServiceInfoForSearchDTO::getJdPrice).collect(Collectors.toList());
            if (doctorInfoDto.getHaveFamilyService() && Objects.nonNull(doctorInfoDto.getFamilyServiceMinPrice())) {
                servicePrices.add(doctorInfoDto.getFamilyServiceMinPrice());
            }
            if (doctorInfoDto.getHaveDoctorTeamService() && Objects.nonNull(doctorInfoDto.getDoctorTeamServiceMinPrice())) {
                servicePrices.add(doctorInfoDto.getDoctorTeamServiceMinPrice());
            }
            BigDecimal serviceMinPrice = servicePrices.stream().filter(price -> Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) >= 0).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            BigDecimal fractionalPart = serviceMinPrice.divideAndRemainder(BigDecimal.valueOf(1))[1];
            if (fractionalPart.compareTo(BigDecimal.ZERO) > 0) {
                serviceMinPrice = serviceMinPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
            }
            BigDecimal divideResult = serviceMinPrice.divide(BigDecimal.valueOf(10000), BigDecimal.ROUND_HALF_DOWN);
            if (divideResult.compareTo(BigDecimal.valueOf(1)) > 0) {
                serviceMinPriceStr = "￥"+divideResult.setScale(1, BigDecimal.ROUND_HALF_UP)+"万起";
            } else {
                serviceMinPriceStr = "￥"+serviceMinPrice.stripTrailingZeros().toPlainString()+"起";
            }

            priceDiscountsVolunteerDiag.setActivityRemainingNum(remainingNum.get());
            if (Objects.nonNull(priceDiscountsVolunteerDiag.getVolunteerDiag()) && priceDiscountsVolunteerDiag.getVolunteerDiag()) {
                priceDiscountsVolunteerDiag.setServiceMinPrice("￥0起");
            } else {
                priceDiscountsVolunteerDiag.setServiceMinPrice(serviceMinPriceStr);
            }

            //由于第七层的部分信息需要在此组件生成，所以先判断显示配置中是否包含最后一层显示配置，有的话再set对象
            if (Objects.nonNull(doctorListSearchSuppor) && CollectionUtils.isNotEmpty(doctorListSearchSuppor.getDoctorModuleList())
                    && doctorListSearchSuppor.getDoctorModuleList().contains(DuccConstant.FLOOR7_CONFIG_KEY)) {
                doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
            }
        }
    }
}
