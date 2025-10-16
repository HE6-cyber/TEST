package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.ScheduleTemplateExportClientRPC;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.schedule.client.domain.*;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * @author lijingyi30
 * @date 2023-05-08 16:06
 */

@Slf4j
@Service
public class ScheduleTemplateExportClientRPCImpl implements ScheduleTemplateExportClientRPC {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private ScheduleTemplateExportClient scheduleTemplateExportClient;
    @Resource
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.ScheduleTemplateExportClientRPCImpl.batchQueryDoctorEarliestSchedule",mState = {
            JProEnum.TP,JProEnum.FunctionError})
    public List<DoctorEarliestScheduleStatusDTO> batchQueryDoctorEarliestSchedule(Long benefitId,List<Long> doctorIds, Integer itemType, List<DoctorListItemDTO> doctorListItemDTOS){
        BatchDoctorScheduleParam batchDoctorScheduleParam = new BatchDoctorScheduleParam();
        List<EquityCategoryDoctorDTO> equityCategoryDoctorDTOS = rightItemRecordServiceRpc.getItemDoctorInfo(benefitId);
        HashMap<Long,Object> skuMap = new HashMap<>();
        for(EquityCategoryDoctorDTO doctorDTO:equityCategoryDoctorDTOS){
            skuMap.put(doctorDTO.getDoctorId(),doctorDTO.getSkuId());
        }
        List<DoctorItemInfo> doctorItemInfos = new ArrayList<>();
        for(DoctorListItemDTO dto:doctorListItemDTOS){
            DoctorItem doctorItem = new DoctorItem();
            doctorItem.setOriginOrgId(dto.getDoctorId());
            doctorItem.setItemType(itemType);
            doctorItem.setOriginItemId(skuMap.get(dto.getDoctorId()).toString());
            List<DoctorItem> doctorItems = new ArrayList<>();
            doctorItems.add(doctorItem);
            DoctorItemInfo doctorItemInfo = new DoctorItemInfo();
            doctorItemInfo.setOriginOrgId(dto.getDoctorId());
            doctorItemInfo.setItemTypes(doctorItems);
            doctorItemInfos.add(doctorItemInfo);
        }
        batchDoctorScheduleParam.setDoctorList(doctorItemInfos);
        //当前时间
        LocalDateTime currentDateTime = LocalDateTime.now();
        Date currentDate = Date.from(currentDateTime.atZone(ZoneId.systemDefault()).toInstant());
        //七天后的时间
        LocalDateTime sevenDaysAgoDateTime = currentDateTime.plusDays(7);
        Date sevenDaysAgoDate = Date.from(sevenDaysAgoDateTime.atZone(ZoneId.systemDefault()).toInstant());
        batchDoctorScheduleParam.setScheduleStartTime(currentDate);
        batchDoctorScheduleParam.setScheduleEndTime(sevenDaysAgoDate);
        batchDoctorScheduleParam.setBusinessTypeId(1102);
        batchDoctorScheduleParam.setTenantId("JD8888");
        batchDoctorScheduleParam.setToken("ab321d");
        logger.info("RightItemDoctorListSearch|queryBeneficialIdDoctorList, batchDoctorScheduleParam={}",JsonUtil.toJSONString(batchDoctorScheduleParam));
        try {
            JsfResult<List<DoctorEarliestScheduleStatusDTO>> result = scheduleTemplateExportClient.batchQueryDoctorEarliestSchedule(batchDoctorScheduleParam, ClientUtil.buildClientInfo("ab321d"));
            logger.info("RightItemDoctorListSearch|queryBeneficialIdDoctorList, result={}",JsonUtil.toJSONString(result));
            if(ObjectUtils.isEmpty(result)||!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())|| CollectionUtil.isEmpty(result.getData())){
                logger.error("ScheduleTemplateExportClientRPCImpl.batchQueryDoctorEarliestSchedule | RPC调用异常，result={}",JsonUtil.toJSONString(result));
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            List<DoctorEarliestScheduleStatusDTO> list = result.getData();
            list.sort(Comparator.nullsLast(
                    Comparator.comparing(DoctorEarliestScheduleStatusDTO::getEarliestScheduleDate, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(Comparator.nullsLast(Comparator.comparingInt(dto -> dto.getStartHour() == null ? -1 : dto.getStartHour())))
                            .thenComparing(Comparator.nullsLast(Comparator.comparingInt(dto -> dto.getStartMinute() == null ? -1 : dto.getStartMinute())))));
            return list;
        }catch (Exception e){
            logger.error("ScheduleTemplateExportClientRPCImpl.batchQueryDoctorEarliestSchedule | error :",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.front.rpc.ScheduleTemplateExportClientRPCImpl.batchQueryDoctorSchedule",mState = {
            JProEnum.TP,JProEnum.FunctionError})
    public List<DoctorEarliestScheduleStatusDTO> batchQueryDoctorSchedule(HashMap<Long,List<DoctorItem>> skuMap, List<DoctorListItemDTO> doctorListItemDTOS){
        try {
            BatchDoctorScheduleParam batchDoctorScheduleParam = new BatchDoctorScheduleParam();
            List<DoctorItemInfo> doctorItemInfos = new ArrayList<>();
            for(DoctorListItemDTO dto:doctorListItemDTOS){
                DoctorItem doctorItem = new DoctorItem();
                doctorItem.setOriginOrgId(dto.getDoctorId());
                List<DoctorItem> doctorItems = skuMap.get(dto.getDoctorId());
                DoctorItemInfo doctorItemInfo = new DoctorItemInfo();
                doctorItemInfo.setOriginOrgId(dto.getDoctorId());
                doctorItemInfo.setItemTypes(doctorItems);
                doctorItemInfos.add(doctorItemInfo);
            }
            batchDoctorScheduleParam.setDoctorList(doctorItemInfos);
            //当前时间
            LocalDateTime currentDateTime = LocalDateTime.now();
            Date currentDate = Date.from(currentDateTime.atZone(ZoneId.systemDefault()).toInstant());
            //七天后的时间
            LocalDateTime sevenDaysAgoDateTime = currentDateTime.plusDays(7);
            Date sevenDaysAgoDate = Date.from(sevenDaysAgoDateTime.atZone(ZoneId.systemDefault()).toInstant());
            batchDoctorScheduleParam.setScheduleStartTime(currentDate);
            batchDoctorScheduleParam.setScheduleEndTime(sevenDaysAgoDate);
            batchDoctorScheduleParam.setBusinessTypeId(1102);
            batchDoctorScheduleParam.setTenantId("JD8888");
            batchDoctorScheduleParam.setToken("ab321d");
            logger.info("RightItemDoctorListSearch|batchQueryDoctorSchedule, batchDoctorScheduleParam={}",JsonUtil.toJSONString(batchDoctorScheduleParam));

            JsfResult<List<DoctorEarliestScheduleStatusDTO>> result = scheduleTemplateExportClient.batchQueryDoctorEarliestSchedule(batchDoctorScheduleParam, ClientUtil.buildClientInfo("ab321d"));
            logger.info("RightItemDoctorListSearch|batchQueryDoctorSchedule, result={}",JsonUtil.toJSONString(result));
            if(ObjectUtils.isEmpty(result)||!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())|| CollectionUtil.isEmpty(result.getData())){
                logger.error("ScheduleTemplateExportClientRPCImpl.batchQueryDoctorSchedule | RPC调用异常，result={}",JsonUtil.toJSONString(result));
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            List<DoctorEarliestScheduleStatusDTO> list = result.getData();
            list.sort(Comparator.nullsLast(
                    Comparator.comparing(DoctorEarliestScheduleStatusDTO::getEarliestScheduleDate, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(Comparator.nullsLast(Comparator.comparingInt(dto -> dto.getStartHour() == null ? -1 : dto.getStartHour())))
                            .thenComparing(Comparator.nullsLast(Comparator.comparingInt(dto -> dto.getStartMinute() == null ? -1 : dto.getStartMinute())))));
            return list;
        }catch (Exception e){
            logger.error("ScheduleTemplateExportClientRPCImpl.batchQueryDoctorSchedule | error :",e);
        }
        return null;
    }

    @Override
    public List<ScheduleTemplateClientDTO> queryScheduleByConfigDate(String originOrgId, Date fromDay, Date toDay,String pin,String originItemId) {
        ScheduleMergedClientParam param = new ScheduleMergedClientParam();
        param.setOriginOrgId(originOrgId);
        param.setFromDay(fromDay);
        param.setToDay(toDay);
        param.setItemType(12);
        param.setTenantId("JD8888");
        param.setToken("ab321d");
        param.setBusinessTypeId(1102);
        param.setUserPin(pin);
        param.setScheduleType(11);
        param.setOriginItemId(originItemId);
        logger.info("RightItemDoctorListSearch|queryScheduleByConfigDate, param={}",JsonUtil.toJSONString(param));
        try {
            JsfResult<List<ScheduleTemplateClientDTO>> result = scheduleTemplateExportClient.queryScheduleByConfigDate(param,ClientUtil.buildClientInfo("ab321d"));
            logger.info("RightItemDoctorListSearch|queryScheduleByConfigDate, result={}",JsonUtil.toJSONString(result));
            if(ObjectUtils.isEmpty(result)||!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                logger.error("ScheduleTemplateExportClientRPCImpl.queryScheduleByConfigDate | RPC调用异常，result={}",JsonUtil.toJSONString(result));
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            List<ScheduleTemplateClientDTO> list = result.getData();
            return list;
        }catch (Exception e){
            logger.error("ScheduleTemplateExportClientRPCImpl.queryScheduleByConfigDate | error :",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
