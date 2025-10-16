package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.TreeHoleButtonDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.schedule.client.domain.DoctorItem;
import com.jdh.nethp.schedule.client.domain.DoctorScheduleParam;
import com.jdh.nethp.schedule.client.domain.DoctorScheduleStatusDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 解忧树洞按钮组件
 * 解忧树洞医生列表专用组件，配置于：DOCTOR_LIST_treeHole
 *
 * @author pengdeman
 */
@Slf4j
@Component("treeHoleButton")
public class TreeHoleButtonUnitImpl implements DoctorListSearchServiceUnit {

    @Autowired
    private ScheduleTemplateExportClientRpc scheduleTemplateExportClientRpc;

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Override
    @JProfiler(jKey = "doctor_list_frame_treeHoleButton_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {

        log.info("doctor_list_frame_treeHoleButton->reserveEnable start userPin={}", doctorListSearchSuppor.getPin());

        // 获取医生最小时长电话服务的sku信息
        Map<Long, Long> doctorIdSkuId = this.getDoctorIdSkuId(doctorListItemDtos);

        // 获取医生解忧树洞心理咨询排班情况
        Map<Long, Boolean> reserveEnable = this.getReserveEnable(doctorListItemDtos, doctorIdSkuId);

        // 构建医生解忧树洞心理咨询排班预约按钮信息
        doctorListItemDtos.forEach(doctorListItem -> this.setTreeHoleButton(doctorListItem, reserveEnable));

    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_treeHoleButton", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("doctor_list_frame_treeHoleButton->componentExecute start userPin={}", doctorListSearchSuppor.getPin());

        // 获取医生最小时长电话服务的sku信息
        Map<Long, Long> doctorIdSkuId = this.getDoctorIdSkuId(doctorItemList);

        // 获取医生解忧树洞心理咨询排班情况
        Map<Long, Boolean> reserveEnable = this.getReserveEnable(doctorItemList, doctorIdSkuId);

        // 构建医生解忧树洞心理咨询排班预约按钮信息
        doctorItemList.forEach(doctorListItem -> this.setTreeHoleButton(doctorListItem, reserveEnable));
    }

    /**
     * 获取医生电话服务时长最小的sku
     *
     * @param doctorListItemDtos 医生列表信息
     * @return 医生id和最小电话服务时长sku
     */
    private Map<Long, Long> getDoctorIdSkuId(List<DoctorListItemDTO> doctorListItemDtos) {
        Map<Long, Long> doctorIdSkuId = Maps.newHashMapWithExpectedSize(doctorListItemDtos.size());
        try {
            List<Long> doctorIdList = doctorListItemDtos.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toList());
            DoctorBatchClientParam param = new DoctorBatchClientParam();
            param.setDoctorIdSet(new HashSet<>(doctorIdList));
            param.setTenantId("JD8888");
            List<DoctorInfoClientDTO> doctorInfoClients = doctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param);
            if (CollectionUtil.isEmpty(doctorInfoClients)) {
                return doctorIdSkuId;
            }
            for (DoctorInfoClientDTO doctorInfoClientDTO : doctorInfoClients) {
                if (CollectionUtil.isEmpty(doctorInfoClientDTO.getDoctorServiceInfoList())) {
                    continue;
                }
                try {
                    // 抽取上架的电话服务
                    List<DoctorServiceInfoClientDTO> filterDoctorService = doctorInfoClientDTO.getDoctorServiceInfoList().stream()
                            .filter(doctorService -> (DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorService.getOnSellStatus())
                                    && Objects.nonNull(doctorService.getServiceGroupId()) && (doctorService.getServiceGroupId().equals(3)
                                    || doctorService.getServiceGroupId().equals(3001)))).collect(Collectors.toList());
                    log.info("TreeHoleButtonUnitImpl->buildDoctorListInfo->filterDoctorService={}", JsonUtil.toJSONString(filterDoctorService));
                    if (CollectionUtil.isEmpty(filterDoctorService)) {
                        continue;
                    }
                    List<DoctorServiceInfoClientDTO> sortedDoctorService = filterDoctorService.stream().filter(doctorService -> Objects.nonNull(doctorService.getTelephoneServiceLength()))
                            .sorted(Comparator.comparing(DoctorServiceInfoClientDTO::getTelephoneServiceLength)).collect(Collectors.toList());
                    log.info("TreeHoleButtonUnitImpl->buildDoctorListInfo->sortedDoctorService={}", JsonUtil.toJSONString(sortedDoctorService));
                    if (CollectionUtil.isNotEmpty(sortedDoctorService)) {
                        doctorIdSkuId.put(doctorInfoClientDTO.getDocId(), sortedDoctorService.get(0).getSkuId());
                    }
                } catch (Exception e) {
                    log.error("TreeHoleButtonUnitImpl->buildDoctorListInfo->filter error=", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_TREE_HOLE_BUTTON_QUERY_DOCTOR_INFO_BY_ID_LIST_ERROR, String.format("解忧树洞医生列表-查询医生服务信息报警!!，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                }
            }
        } catch (Exception e) {
            log.error("TreeHoleButtonUnitImpl->buildDoctorListInfo->doctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_TREE_HOLE_BUTTON_QUERY_DOCTOR_INFO_BY_ID_LIST_ERROR, String.format("解忧树洞医生列表-查询医生服务信息报警!!，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        log.info("TreeHoleButtonUnitImpl->buildDoctorListInfo->doctorIdSkuId={}", JsonUtil.toJSONString(doctorIdSkuId));
        return doctorIdSkuId;
    }


    /**
     * 获取医生解忧树洞电话服务可预约情况
     *
     * @param doctorListItemDtos 医生列表信息
     * @return 医生id和可预约情况
     */
    private Map<Long, Boolean> getReserveEnable(List<DoctorListItemDTO> doctorListItemDtos, Map<Long, Long> doctorIdSkuId) {
        Map<Long, Boolean> reserveEnable = Maps.newHashMapWithExpectedSize(doctorListItemDtos.size());
        try {
            List<DoctorItem> doctorItems = this.buildDoctorItemsParam(doctorListItemDtos, doctorIdSkuId);
            if (CollectionUtil.isNotEmpty(doctorItems)) {
                DoctorScheduleParam doctorScheduleParam = new DoctorScheduleParam();
                doctorScheduleParam.setDoctorList(doctorItems);
                doctorScheduleParam.setBusinessTypeId(1102);
                doctorScheduleParam.setToken("ab321d");
                doctorScheduleParam.setTenantId("JD8888");
                doctorScheduleParam.setScheduleStartTime(new Date());
                doctorScheduleParam.setScheduleEndTime(DateUtil.addDays(new Date(), 7));
                List<DoctorScheduleStatusDTO> doctorScheduleStatus = scheduleTemplateExportClientRpc.batchQueryDoctorScheduleStatus(doctorScheduleParam);
                if (Objects.nonNull(doctorScheduleStatus) && CollectionUtil.isNotEmpty(doctorScheduleStatus)) {
                    doctorScheduleStatus.forEach(ds -> reserveEnable.put(ds.getOriginOrgId(), Objects.nonNull(ds.getReserveEnable()) && ds.getReserveEnable() == 1));
                }
            }
        } catch (Exception e) {
            log.error("TreeHoleButtonUnitImpl->buildDoctorListInfo->scheduleTemplateExportClientRpc.batchQueryDoctorScheduleStatus error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_TREE_HOLE_BUTTON_BATCH_QUERY_DOCTOR_SCHEDULE_STATUS_ERROR, String.format("解忧树洞医生列表-预约按钮-查询预约状态报警!!，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        log.info("doctor_list_frame_treeHoleButton->reserveEnable={}", JsonUtil.toJSONString(reserveEnable));
        return reserveEnable;
    }

    /**
     * 构建查询参数
     *
     * @param doctorListItemDtos 医生信息
     * @return 查询参数集合
     */
    private List<DoctorItem> buildDoctorItemsParam(List<DoctorListItemDTO> doctorListItemDtos, Map<Long, Long> doctorIdSkuId) {
        List<DoctorItem> doctorItems = new ArrayList<>();
        doctorListItemDtos.forEach(doctorListItem -> {
            DoctorItem doctorItem = new DoctorItem();
            doctorItem.setOriginItemId(Objects.nonNull(doctorIdSkuId.get(doctorListItem.getDoctorId())) ? doctorIdSkuId.get(doctorListItem.getDoctorId()).toString() : null);
            doctorItem.setOriginOrgId(doctorListItem.getDoctorId());
            // 2：视频，3：电话
            doctorItem.setItemType(3);
            doctorItems.add(doctorItem);
        });
        return doctorItems;
    }

    /**
     * 设置解忧树洞医生列表按钮属性
     *
     * @param doctorListItem 医生列表信息
     * @param reserveEnable 可预约信息
     */
    private void setTreeHoleButton(DoctorListItemDTO doctorListItem, Map<Long, Boolean> reserveEnable) {
        TreeHoleButtonDTO treeHoleButton = new TreeHoleButtonDTO();
        if (Objects.nonNull(reserveEnable.get(doctorListItem.getDoctorId())) && reserveEnable.get(doctorListItem.getDoctorId())) {
            treeHoleButton.setButtonText("预约");
            treeHoleButton.setButtonStatus(1);
            treeHoleButton.setJumpUrl(String.format("https://m.healthjd.com/s/phoneInquiryNew?id=%d&submitBusinessScene=419", doctorListItem.getDoctorId()));
        } else {
            treeHoleButton.setButtonText("当前已约满");
            treeHoleButton.setButtonStatus(0);
            treeHoleButton.setJumpUrl("");
        }
        doctorListItem.setTreeHoleButton(treeHoleButton);
    }
}
