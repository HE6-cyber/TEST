//package com.jd.newnethp.diag.front.center.script.diagList
//
//import com.jd.medicine.base.common.util.CollectionUtil
//import com.jd.medicine.base.common.util.JsonUtil
//import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum
//import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListStyleEnum
//import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum
//import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
//import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum
//import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum
//import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
//import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
//import com.jd.ump.profiler.CallerInfo
//import org.apache.commons.collections.MapUtils
//import org.slf4j.Logger
//import org.slf4j.LoggerFactory
//
///**
// * 问诊单列表数据加工-构建样式信息（依赖：diagListCalculateDiagOrderStatus）
// * @author chenweixu3
// * @date 2023/5/4 6:12 PM
// **/
//class DiagListBuildStyleInfoFass extends SingletonScript {
//
//    private Logger logger = LoggerFactory.getLogger(getClass());
//
//    @Override
//    Object run(Binding binding) {
//        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.diagList.DiagListBuildStyleInfoFass");
//        try {
//            String queryBean = (String) binding.getVariable("queryBean");
//            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//            logger.debug("DiagListBuildStyleInfoFass#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
//            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
//            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
//                return;
//            }
//            for (DiagOrderListItemResult item : processDataList) {
//                buildStyleInfo(item, queryDataMap.get(item.getDiagId() + ""));
//            }
//            logger.debug("DiagListBuildStyleInfoFass#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
//        } catch (Throwable t) {
//            UmpUtil.getInstance().error(callerInfo);
//            throw t;
//        } finally {
//            UmpUtil.getInstance().end(callerInfo);
//        }
//    }
//
//    private void buildStyleInfo(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
//        if (Objects.isNull(diagOrderListItemResult) || Objects.isNull(queryDiagListDTO)) {
//            return;
//        }
//        List<String> styleList = new ArrayList<>(10);
//        diagOrderListItemResult.setStyleList(styleList);
//        //1.问诊完成的时候需要盖戳
//        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())) {
//            styleList.add(DiagOrderListStyleEnum.FINISH_STAMP.getCode());
//        }
//
//        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
//        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
//        Integer businessScene = innerBusinessData.getBusinessScene();
//        //默认展示文案
//        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType()) || DiagTypeEnum.CARE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "图文问诊");
//        }
//        if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by video" : (Objects.equals(queryDiagListDTO.getBusinessType(), 35) ? "视频门诊" : "视频问诊"));
//        }else if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by phone" : "电话问诊");
//        }
//        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "团队问诊");
//        }else if(DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "专家会诊");
//        }else if(DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "预约加号");
//        }else if(DiagTypeEnum.VIDEO_FAST_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "极速视频");
//        }
//        if(VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())){
//            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }else if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("视频问诊");
//            }else if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("电话问诊");
//            }
//        }
//        if(VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())){
//            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }else if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("健康咨询");
//            }else if(DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("特需服务");
//            }
//        }
//
//        if(VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())){
//            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }else if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("健康咨询");
//            }
//        }
//        if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("极速电话");
//        }else if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("随访服务");
//        }else if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("医患问答");
//        }else if (DiagTypeEnum.INDIAG_PHONE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("诊中电话");
//        }else if (Integer.valueOf(10029).equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("图文加购");
//        }
//        // 权益私人医生标签处理
//        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生" : "会员服务");
//        }else if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生图文" : "会员服务图文");
//        }else if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生电话" : "会员服务电话");
//        }else if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生视频" : "会员服务视频");
//        }else if (Objects.equals(BusinessSceneEnum.MEI_XIN.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName("极速图文");
//        }else if (Objects.equals(483, businessScene)||Objects.equals(504, businessScene)) {
//            diagOrderListItemResult.setDiagLabelName("心理评估");
//        }
//        if(Objects.equals(650, businessScene)){
//            diagOrderListItemResult.setDiagLabelName("图文问诊");
//        }
//    }
//
//}