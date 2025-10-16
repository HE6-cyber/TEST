package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 已迁移至fass ID：DiagListBuildStyleInfoFass
 * 问诊单列表数据加工-构建样式信息（依赖：diagListCalculateDiagOrderStatus）
 * @author chenweixu3
 * @date 2023/3/10 2:19 PM
 **/
@Deprecated
@Slf4j
@Service("diagListBuildStyleInfo")
public class DiagListBuildStyleInfoImpl implements ListDataProcess {

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListBuildStyleInfoImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListBuildStyleInfoImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        for (DiagOrderListItemResult item : processDataList) {
            buildStyleInfo(item, queryDataMap.get(item.getDiagId() + ""));
        }
        log.debug("DiagListBuildStyleInfoImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

    private void buildStyleInfo(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (Objects.isNull(diagOrderListItemResult) || Objects.isNull(queryDiagListDTO)) {
            return;
        }
        List<String> styleList = new ArrayList<>(10);
        diagOrderListItemResult.setStyleList(styleList);
        //1.问诊完成的时候需要盖戳
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())) {
            styleList.add(DiagOrderListStyleEnum.FINISH_STAMP.getCode());
        }

        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        Integer businessScene = innerBusinessData.getBusinessScene();
        //默认展示文案
        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType()) || DiagTypeEnum.CARE.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "图文问诊");
        }
        if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by video" : "视频问诊");
        }
        if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by phone" : "电话问诊");
        }
        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "团队问诊");
        }
        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "专家会诊");
        }
        if(DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "预约加号");
        }
        if(VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())){
            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType())){
                diagOrderListItemResult.setDiagLabelName("在线复诊");
            }
            if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
                diagOrderListItemResult.setDiagLabelName("视频问诊");
            }
            if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
                diagOrderListItemResult.setDiagLabelName("电话问诊");
            }
        }
        if(VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())){
            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
                diagOrderListItemResult.setDiagLabelName("在线复诊");
            }
            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
                diagOrderListItemResult.setDiagLabelName("健康咨询");
            }
            if(DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(queryDiagListDTO.getDiagType())){
                diagOrderListItemResult.setDiagLabelName("特需服务");
            }
        }

        if(VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())){
            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
                diagOrderListItemResult.setDiagLabelName("在线复诊");
            }
            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
                diagOrderListItemResult.setDiagLabelName("健康咨询");
            }
        }
        if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName("极速电话");
        }
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName("随访服务");
        }
        if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName("医患问答");
        }
        if (DiagTypeEnum.INDIAG_PHONE.getId().equals(queryDiagListDTO.getDiagType())){
            diagOrderListItemResult.setDiagLabelName("诊中电话");
        }
        // 权益私人医生标签处理
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生" : "会员服务");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生图文" : "会员服务图文");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生电话" : "会员服务电话");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生视频" : "会员服务视频");
        }
    }

}