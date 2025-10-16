package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListRedisConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 问诊单列表数据加工-构建医生信息（依赖：diagListCalculateDiagOrderStatus）
 * @author chenweixu3
 * @date 2023/3/10 2:10 PM
 **/
@Slf4j
@Service("diagListBuildDoctorInfo")
public class DiagListBuildDoctorInfoImpl implements ListDataProcess {

    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListBuildDoctorInfoImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListBuildDoctorInfoImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        for (DiagOrderListItemResult item : processDataList) {
            buildDoctorInfo(item, queryDataMap.get(item.getDiagId() + ""));
        }
        log.debug("DiagListBuildDoctorInfoImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

    private void buildDoctorInfo(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        String virtualDoctorHeadPortrait = listDuccConfigManager.getStaticVirtualDoctorHeadPortrait();
        String virtualDoctorNameContent = listDuccConfigManager.getStaticVirtualDoctorNameContent();
        // 判断是否为非定向单
        Boolean isNotDirectionalDiag = DiagCheckUtil.checkExtremeSpeedDiag(queryDiagListDTO.getDiagType());
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        // 1.如果是非定向单
        if (isNotDirectionalDiag || Objects.equals(innerBusinessData.getBusinessScene(),649)) {
            DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(queryDiagListDTO.getReceptionSkuId());
            // 头像链接和科室信息是接诊医生是否确认的维度
            // 1.1接诊医生未确定时不展示科室信息
            if (queryDiagListDTO.getReceptionDoctorId() == null) {
                diagOrderListItemResult.setDoctorHeadPortrait(virtualDoctorHeadPortrait);
                diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_UN_CONFIRM.getCode());
            } else {
                // 1.2接诊医生已确定
                DoctorBaseInfoClientDTO doctorHeadPortrait = this.getDoctorHeadPortrait(queryDiagListDTO.getReceptionDoctorId(), queryDiagListDTO.getVenderId(), queryDiagListDTO.getTenantType());
                diagOrderListItemResult.setDoctorHeadPortrait(doctorHeadPortrait.getDoctorHeadPic());
                diagOrderListItemResult.setProfessionType(doctorHeadPortrait.getProfessionType());
                diagOrderListItemResult.setProfessionTypeName(doctorHeadPortrait.getProfessionTypeName());
                diagOrderListItemResult.setStatus(doctorHeadPortrait.getStatus());
                diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
                diagOrderListItemResult.setFirstDepartment(queryDiagListDTO.getReceptionFirstDepartmentName());
                diagOrderListItemResult.setSecondDepartment(queryDiagListDTO.getReceptionSecondDepartmentName());
                if (overSeas && doctorEnglishInfoEnum != null) {
                    diagOrderListItemResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
                }
            }
            if (overSeas && doctorEnglishInfoEnum != null) {
                queryDiagListDTO.setReceptionDoctorName(doctorEnglishInfoEnum.getDoctorName());
                virtualDoctorNameContent = "Your doctor is coming soon.";
            }
            // 计算医生名称是通过订单状态的维度
            this.calculateDoctorName(diagOrderListItemResult, queryDiagListDTO, virtualDoctorNameContent);
        } else {
            // 2.定向单
            DoctorBaseInfoClientDTO doctorHeadPortrait = this.getDoctorHeadPortrait(queryDiagListDTO.getDoctorId(), queryDiagListDTO.getVenderId(), queryDiagListDTO.getTenantType());
            diagOrderListItemResult.setDoctorHeadPortrait(doctorHeadPortrait.getDoctorHeadPic());
            diagOrderListItemResult.setProfessionType(doctorHeadPortrait.getProfessionType());
            diagOrderListItemResult.setProfessionTypeName(doctorHeadPortrait.getProfessionTypeName());
            diagOrderListItemResult.setStatus(doctorHeadPortrait.getStatus());
            diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
            diagOrderListItemResult.setFirstDepartment(queryDiagListDTO.getFirstDepartmentName());
            diagOrderListItemResult.setSecondDepartment(queryDiagListDTO.getSecondDepartmentName());
            diagOrderListItemResult.setDoctorName(queryDiagListDTO.getDoctorName());
            if (overSeas) {
                DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(queryDiagListDTO.getSkuId());
                if (doctorEnglishInfoEnum != null) {
                    diagOrderListItemResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
                    diagOrderListItemResult.setDoctorName(doctorEnglishInfoEnum.getDoctorName());
                }
            }
            // 专家团队要展示团队名称
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(queryDiagListDTO.getDiagType())) {
                String businessData = queryDiagListDTO.getBusinessData();
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null) {
                    diagOrderListItemResult.setDoctorName(jsonObject.get("teamName") != null? jsonObject.get("teamName").toString() : null);
                }
            }
        }
    }

    /**
     * 根据医生id获取医生头像
     */
    private DoctorBaseInfoClientDTO getDoctorHeadPortrait(Long doctorId, Long venderId, String tenantType) {
        DoctorBaseInfoClientDTO resultDto = new DoctorBaseInfoClientDTO();
        try {
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(doctorId);
            doctorDetailClientParam.setTenantId(tenantType);
            doctorDetailClientParam.setStatus(-1);
            if (venderId == null || VenderIdEnum.JINGDONG.getId().equals(venderId)) {
                // 1.如果doctorId为空,则返回默认头像链接
                if (doctorId == null || doctorId < 0) {
                    resultDto.setDoctorHeadPic(ListConstants.DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT);
                    resultDto.setStatus(1);
                    return resultDto;
                }
                // 2.先从缓存中获取,如果获取成功则直接返回
                String doctorHeadPortrait = jimRedisService.get(ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + doctorId);
                if (StringUtil.isNotBlank(doctorHeadPortrait)) {
                    return JsonUtil.parseObject(doctorHeadPortrait, DoctorBaseInfoClientDTO.class);
                }
                // 3.缓存中没有头像,则在线拉取医生头像
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                if (doctorBaseInfoClientDTO != null && StringUtils.isNotBlank(doctorBaseInfoClientDTO.getDoctorHeadPic()) && doctorBaseInfoClientDTO.getStatus() != null) {
                    jimRedisService.setEx(ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO), ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT, TimeUnit.MINUTES);
                    resultDto.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
                    resultDto.setStatus(doctorBaseInfoClientDTO.getStatus());
                    resultDto.setProfessionType(doctorBaseInfoClientDTO.getProfessionType());
                    resultDto.setProfessionTypeName(doctorBaseInfoClientDTO.getProfessionTypeName());
                    return resultDto;
                }
            } else {
                // 2.先从缓存中获取,如果获取成功则直接返回
                String doctorHeadPortrait = jimRedisService.get(ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + venderId + doctorId);
                if (StringUtil.isNotBlank(doctorHeadPortrait)) {
                    return JsonUtil.parseObject(doctorHeadPortrait, DoctorBaseInfoClientDTO.class);
                }
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                if (doctorBaseInfoClientDTO != null && StringUtils.isNotBlank(doctorBaseInfoClientDTO.getDoctorHeadPic()) && doctorBaseInfoClientDTO.getStatus() != null) {
                    jimRedisService.setEx(ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + venderId + doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO), ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT, TimeUnit.MINUTES);
                    resultDto.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
                    resultDto.setStatus(doctorBaseInfoClientDTO.getStatus());
                    resultDto.setProfessionType(doctorBaseInfoClientDTO.getProfessionType());
                    resultDto.setProfessionTypeName(doctorBaseInfoClientDTO.getProfessionTypeName());
                    return resultDto;
                }
            }
            // 4.在线无法拉取医生头像,则使用默认头像链接
            resultDto.setDoctorHeadPic(ListConstants.DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT);
            resultDto.setStatus(1);
            return resultDto;
        } catch (Throwable e) {
            log.error("DiagListBuildDoctorInfoImpl#getDoctorHeadPortrait -> 返回默认医生头像, doctorId={} has error", doctorId, e);
            resultDto.setDoctorHeadPic(ListConstants.DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT);
            resultDto.setStatus(1);
            return resultDto;
        }
    }

    /**
     * 计算医生名称
     */
    private void calculateDoctorName(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, String virtualDoctorNameContent) {
        DiagOrderStatusEnum diagOrderStatusEnum = DiagOrderStatusEnum.fromId(diagOrderListItemResult.getOrderStatus());
        switch (diagOrderStatusEnum) {
            case WAIT_PAY:
                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
                break;
            case WAIT_DIAG:
                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
                break;
            case IN_DIAG:
                diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
                break;
            case FINISH_DIAG:
                diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
                break;
            case CANCELED:
                diagOrderListItemResult.setDoctorName(ListConstants.DIAG_LIST_JD_DOCTOR_HELPER);
                break;
            case IN_REFUND:
            case FINISH_REFUND:
                if (queryDiagListDTO.getReceptionDoctorId() != null) {
                    diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
                } else {
                    diagOrderListItemResult.setDoctorName(ListConstants.DIAG_LIST_JD_DOCTOR_HELPER);
                }
                break;
            case IN_TRIAGE_DOCTOR:
                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
                break;
            default:
                break;
        }
    }

}