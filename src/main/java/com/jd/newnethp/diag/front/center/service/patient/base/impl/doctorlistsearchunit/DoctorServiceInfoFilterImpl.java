package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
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
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生服务列表信息构建组件（包含7层最低服务价格逻辑）
 * 用户首单医生列表专用组件，配置于first_order_right_doctor_list
 *
 * 原来的 floor6 找出最低价格是把所有 sku价格判断，现在是需要把过滤服务之后的sku价格找出来
 * @author pengdeman
 */
@Slf4j
@Service("floor6filter")
public class DoctorServiceInfoFilterImpl implements DoctorListSearchServiceUnit {

    @Resource
    private ActivityService activityService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor6filter_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        try {
            log.info("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> doctorInfoDtoMap:{}", JsonUtil.toJSONString(doctorInfoDtoMap));
            if (MapUtils.isNotEmpty(doctorInfoDtoMap)) {
                // 查询医生的义诊活动信息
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

                    log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> sortDoctorServices:{}", JsonUtil.toJSONString(sortDoctorServices));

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

                    //查询设置最低价sku
                    Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
                    //服务判空处理
                    if(Objects.nonNull(sortDoctorServices)){
                        lowestSku = sortDoctorServices.stream().filter(service -> Objects.nonNull(service) && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus()))
                                .min(Comparator.comparing(DoctorServiceInfoForSearchDTO::getJdPrice))
                                .map(service -> service.getSkuId()).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
                    }
                    log.info("查询获取的最低价sku为={}", JsonUtil.toJSONString(lowestSku));
                    doctorListItemDto.setLowestSku(lowestSku);
                    //mtest
                    doctorListItemDto.setmTest(doctorInfoDto.getmTest());

                }
            }
        } catch (Exception e) {
            log.error("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor6filter", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            log.info("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> detailInfoMap:{}", JsonUtil.toJSONString(detailInfoMap));
            if (MapUtils.isNotEmpty(detailInfoMap)) {
                // 查询医生的义诊活动信息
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

                    log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> sortDoctorServices:{}", JsonUtil.toJSONString(sortDoctorServices));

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

                    //查询设置最低价sku
                    Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
                    //服务判空处理
                    if(Objects.nonNull(sortDoctorServices)){
                        lowestSku = sortDoctorServices.stream().filter(service -> Objects.nonNull(service) && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus()))
                                .min(Comparator.comparing(DoctorServiceInfoForSearchDTO::getJdPrice))
                                .map(service -> service.getSkuId()).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
                    }
                    log.info("查询获取的最低价sku为={}", JsonUtil.toJSONString(lowestSku));
                    doctorListItemDto.setLowestSku(lowestSku);
                }
            }
        } catch (Exception e) {
            log.error("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    private void buildVolunteerDiagNew(PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag, List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList, DoctorDetailInfoDTO doctorInfoDto,
                                       Map<String, ActivitySkuDTO> activityMap, DoctorListSearchSupportDTO doctorListSearchSuppor, DoctorListItemDTO doctorListItemDto) {
        AtomicReference<Integer> remainingNum = new AtomicReference<>(0);

        if (Objects.nonNull(doctorInfoDto.getDoctorServiceInfoList())) {
            log.info("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> buildVolunteerDiagNew, doctorInfoDto:{}，activityMap:{}", JsonUtil.toJSONString(doctorInfoDto), JsonUtil.toJSONString(activityMap));
            doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                DoctorServiceInfoForSearchDTO doctorServiceInfo = new DoctorServiceInfoForSearchDTO();
                BeanUtil.copyProperties(doctorServiceInfoDto, doctorServiceInfo);

                // 通过医生id和skuId获取义诊活动信息
                ActivitySkuDTO activitySku = activityMap.get(doctorInfoDto.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
                if (Objects.nonNull(activitySku)) {
                    //有义诊活动名额并且义诊活动价格小于服务价格则使用义诊价格做最低价排序【义诊优化需求，义诊价格可能高于服务价格】
                    if (activitySku.getRemainingNum() > 0 && Objects.nonNull(activitySku.getActivityPrice())
                            && activitySku.getActivityPrice().compareTo(doctorServiceInfo.getJdPrice()) < 0) {
                        doctorServiceInfo.setJdPrice(activitySku.getActivityPrice());
                        priceDiscountsVolunteerDiag.setVolunteerDiag(true);
                        remainingNum.updateAndGet(v -> v + activitySku.getRemainingNum());
                    }
                }
                doctorServiceInfoList.add(doctorServiceInfo);
            });
            log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> buildVolunteerDiagNew, doctorName:{}, doctorServiceInfoList:{}", doctorInfoDto.getDoctorName(), JsonUtil.toJSONString(doctorServiceInfoList));

            //构建义诊数量、价格信息，过滤掉只有 floo6 配置中service
            Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);
            Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) floor6Config.get(DuccConstant.FLOOR6_DOCTOR_SERVICE_INFO);
            List<BigDecimal> servicePrices = doctorServiceInfoList.stream().filter(item->{
                if(!DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(item.getOnSellStatus())){
                    return false;
                }
                String servKey=item.getServiceTypeId()+"-"+item.getBusinessType();
                if(!doctorServiceConfig.keySet().contains(servKey)){
                    return false;
                }
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo->buildVolunteerDiagNew,servKey:{},map:{}",servKey,doctorServiceConfig);
                return true;
            }).map(DoctorServiceInfoForSearchDTO::getJdPrice).collect(Collectors.toList());
            if (Objects.nonNull(doctorInfoDto.getHaveFamilyService()) && doctorInfoDto.getHaveFamilyService() && Objects.nonNull(doctorInfoDto.getFamilyServiceMinPrice())) {
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo->buildVolunteerDiagNew,家庭服务:{}",doctorInfoDto.getHaveFamilyService());
                servicePrices.add(doctorInfoDto.getFamilyServiceMinPrice());
            }
            if (Objects.nonNull(doctorInfoDto.getHaveDoctorTeamService()) && doctorInfoDto.getHaveDoctorTeamService() && Objects.nonNull(doctorInfoDto.getDoctorTeamServiceMinPrice())) {
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo->buildVolunteerDiagNew,家庭服务:{}",doctorInfoDto.getHaveDoctorTeamService());
                servicePrices.add(doctorInfoDto.getDoctorTeamServiceMinPrice());
            }
            String minPriceStr = priceProcessing(servicePrices);

            priceDiscountsVolunteerDiag.setActivityRemainingNum(remainingNum.get());
            priceDiscountsVolunteerDiag.setServiceMinPrice(minPriceStr);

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
            log.info("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> buildVolunteerDiag, doctorInfoDto:{}，activityMap:{}", JsonUtil.toJSONString(doctorInfoDto), JsonUtil.toJSONString(activityMap));
            doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                DoctorServiceInfoForSearchDTO doctorServiceInfo = new DoctorServiceInfoForSearchDTO();
                BeanUtil.copyProperties(doctorServiceInfoDto, doctorServiceInfo);

                // 通过医生id和skuId获取义诊活动信息
                ActivitySkuDTO activitySku = activityMap.get(doctorInfoDto.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
                if (Objects.nonNull(activitySku)) {
                    //有义诊活动名额并且义诊活动价格小于服务价格则使用义诊价格做最低价排序【义诊优化需求，义诊价格可能高于服务价格】
                    if (activitySku.getRemainingNum() > 0 && Objects.nonNull(activitySku.getActivityPrice())
                            && activitySku.getActivityPrice().compareTo(doctorServiceInfo.getJdPrice()) < 0) {
                        doctorServiceInfo.setJdPrice(activitySku.getActivityPrice());
                        priceDiscountsVolunteerDiag.setVolunteerDiag(true);
                        remainingNum.updateAndGet(v -> v + activitySku.getRemainingNum());
                    }
                }
                doctorServiceInfoList.add(doctorServiceInfo);
            });
            log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo -> buildVolunteerDiag, doctorName:{}, doctorServiceInfoList:{}", doctorInfoDto.getDoctorName(), JsonUtil.toJSONString(doctorServiceInfoList));

            //构建义诊数量、价格信息，过滤掉只有 floo6 配置中service
            Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);
            Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) floor6Config.get(DuccConstant.FLOOR6_DOCTOR_SERVICE_INFO);
            List<BigDecimal> servicePrices = doctorServiceInfoList.stream().filter(item->{
                if(!DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(item.getOnSellStatus())){
                    return false;
                }
                String servKey=item.getServiceTypeId()+"-"+item.getBusinessType();
                if(!doctorServiceConfig.keySet().contains(servKey)){
                    return false;
                }
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo,servKey:{},map:{}",servKey,doctorServiceConfig);
                return true;
            }).map(DoctorServiceInfoForSearchDTO::getJdPrice).collect(Collectors.toList());
            if (Objects.nonNull(doctorInfoDto.getHaveFamilyService()) && doctorInfoDto.getHaveFamilyService() && Objects.nonNull(doctorInfoDto.getFamilyServiceMinPrice())) {
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo,家庭服务:{}",doctorInfoDto.getHaveFamilyService());
                servicePrices.add(doctorInfoDto.getFamilyServiceMinPrice());
            }
            if (Objects.nonNull(doctorInfoDto.getHaveDoctorTeamService()) && doctorInfoDto.getHaveDoctorTeamService() && Objects.nonNull(doctorInfoDto.getDoctorTeamServiceMinPrice())) {
                log.debug("DoctorServiceInfoUpgradeImpl -> buildDoctorListInfo,家庭服务:{}",doctorInfoDto.getHaveDoctorTeamService());
                servicePrices.add(doctorInfoDto.getDoctorTeamServiceMinPrice());
            }
            String minPriceStr = priceProcessing(servicePrices);

            priceDiscountsVolunteerDiag.setActivityRemainingNum(remainingNum.get());
            priceDiscountsVolunteerDiag.setServiceMinPrice(minPriceStr);

            //由于第七层的部分信息需要在此组件生成，所以先判断显示配置中是否包含最后一层显示配置，有的话再set对象
            if (Objects.nonNull(doctorListSearchSuppor) && CollectionUtils.isNotEmpty(doctorListSearchSuppor.getDoctorModuleList())
                    && doctorListSearchSuppor.getDoctorModuleList().contains(DuccConstant.FLOOR7_CONFIG_KEY)) {
                doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
            }
        }
    }

    /**
     * 价格处理
     * 从价格集合中找到最低价格
     * 获取最低价格的小数部分，保留两位小数
     * 如果价格超过1万则按X.X万形式展示
     *
     * @param servicePrices 价格集合
     * @return 处理结果
     */
    private String priceProcessing(List<BigDecimal> servicePrices) {
        log.info("DoctorServiceInfoUpgradeImpl->priceProcessing->servicePrices={}", JsonUtil.toJSONString(servicePrices));
        String minPriceStr;
        BigDecimal serviceMinPrice = servicePrices.stream().filter(price -> Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) >= 0).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal fractionalPart = serviceMinPrice.divideAndRemainder(BigDecimal.valueOf(1))[1];
        if (fractionalPart.compareTo(BigDecimal.ZERO) > 0) {
            serviceMinPrice = serviceMinPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        BigDecimal divideResult = serviceMinPrice.divide(BigDecimal.valueOf(10000), BigDecimal.ROUND_HALF_DOWN);
        if (divideResult.compareTo(BigDecimal.valueOf(1)) > 0) {
            minPriceStr = "￥"+divideResult.setScale(1, BigDecimal.ROUND_HALF_UP)+"万元起";
        } else {
            minPriceStr = "￥"+serviceMinPrice.stripTrailingZeros().toPlainString()+"元起";
        }
        return minPriceStr;
    }
}