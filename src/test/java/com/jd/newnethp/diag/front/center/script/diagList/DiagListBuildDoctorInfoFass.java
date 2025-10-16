//package com.jd.newnethp.diag.front.center.script.diagList;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
//import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
//import com.jd.newnethp.diag.front.center.common.enums.DoctorEnglishInfoEnum;
//import com.jd.newnethp.diag.front.center.common.enums.TriageScheduleEnum;
//import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
//import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
//import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
//import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
//import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
//import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
//import groovy.lang.Binding;
//import org.apache.commons.collections.MapUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Set;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//
///**
// * @author xuheng
// * @Classname DiagListBuildDoctorInfoFass
// * @Description 问诊单列表数据加工-构建医生信息（依赖：diagListCalculateDiagOrderStatus）
// * @Date 2024/12/4 下午8:40
// */
//public class DiagListBuildDoctorInfoFass extends SingletonScript {
//    @Autowired
//    private ListDuccConfigManager listDuccConfigManager;
//    @Autowired
//    private DoctorSearchRpc doctorSearchRpc;
//    @Override
//    public Object run(Binding binding) {
//        String queryBean = (String) binding.getVariable("queryBean");
//        BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//        ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//        logger.info("diagList#process -> queryBean={}, beanConfig={}", queryBean, JsonUtil.toJSONString(beanConfig));
//        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
//        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//        if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
//            return null;
//        }
//        Set<Long> collect = queryDataMap.values().stream().map(queryDiagListDTO -> queryDiagListDTO.getReceptionDoctorId() != null ? queryDiagListDTO.getReceptionDoctorId() : queryDiagListDTO.getDoctorId())
//                .collect(Collectors.toSet());
//        DoctorBatchClientParam param = new DoctorBatchClientParam();
//        param.setDoctorIdSet(collect);
//        List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(param);
//        Map<Long, NethpDoctorCombinedDTO> doctorMap = nethpDoctorCombinedDTOS.stream()
//                .collect(Collectors.toMap(NethpDoctorCombinedDTO::getDocId, Function.identity()));
//
//        for (DiagOrderListItemResult item : processDataList) {
//            buildDoctorInfo(item, queryDataMap.get(item.getDiagId() + ""),doctorMap.get(item.getDoctorId()));
//            logger.info("sdasdasdasczzc,orderId={},doctorId={},doctorName={},pic={}", item.getOrderId(), item.getDoctorId(), item.getDoctorName(),item.getDoctorHeadPortrait());
//        }
//        return null;
//    }
//
//    private void buildDoctorInfo(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, NethpDoctorCombinedDTO nethpDoctorCombinedDTO) {
//        String virtualDoctorHeadPortrait = listDuccConfigManager.getStaticVirtualDoctorHeadPortrait();
//        String virtualDoctorNameContent = listDuccConfigManager.getStaticVirtualDoctorNameContent();
//        // 判断是否为非定向单
//        Boolean isNotDirectionalDiag = DiagCheckUtil.checkExtremeSpeedDiag(queryDiagListDTO.getDiagType());
//        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
//        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
//        // 1.如果是非定向单
//        if (isNotDirectionalDiag || Objects.equals(innerBusinessData.getBusinessScene(),649)) {
//            DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(queryDiagListDTO.getReceptionSkuId());
//            // 头像链接和科室信息是接诊医生是否确认的维度
//            // 1.1接诊医生未确定时不展示科室信息
//            if (queryDiagListDTO.getReceptionDoctorId() == null) {
//                diagOrderListItemResult.setDoctorHeadPortrait(virtualDoctorHeadPortrait);
//                diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_UN_CONFIRM.getCode());
//            } else {
//                // 1.2接诊医生已确定
//                diagOrderListItemResult.setDoctorHeadPortrait(ListConstants.DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT);
//                diagOrderListItemResult.setStatus(1);
//                if (nethpDoctorCombinedDTO != null){
//                    diagOrderListItemResult.setDoctorHeadPortrait(nethpDoctorCombinedDTO.getDocHeadPic());
//                    diagOrderListItemResult.setProfessionType(nethpDoctorCombinedDTO.getProfessionType());
//                    diagOrderListItemResult.setProfessionTypeName(nethpDoctorCombinedDTO.getProfessionTypeName());
//                    diagOrderListItemResult.setStatus(nethpDoctorCombinedDTO.getStatus());
//                }
//                diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
//                diagOrderListItemResult.setFirstDepartment(queryDiagListDTO.getReceptionFirstDepartmentName());
//                diagOrderListItemResult.setSecondDepartment(queryDiagListDTO.getReceptionSecondDepartmentName());
//                if (overSeas && doctorEnglishInfoEnum != null) {
//                    diagOrderListItemResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
//                }
//            }
//            if (overSeas && doctorEnglishInfoEnum != null) {
//                queryDiagListDTO.setReceptionDoctorName(doctorEnglishInfoEnum.getDoctorName());
//                virtualDoctorNameContent = "Your doctor is coming soon.";
//            }
//            // 计算医生名称是通过订单状态的维度
//            this.calculateDoctorName(diagOrderListItemResult, queryDiagListDTO, virtualDoctorNameContent);
//        } else {
//            // 2.定向单
//            diagOrderListItemResult.setDoctorHeadPortrait(ListConstants.DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT);
//            diagOrderListItemResult.setStatus(1);
//            if (nethpDoctorCombinedDTO != null){
//                diagOrderListItemResult.setDoctorHeadPortrait(nethpDoctorCombinedDTO.getDocHeadPic());
//                diagOrderListItemResult.setProfessionType(nethpDoctorCombinedDTO.getProfessionType());
//                diagOrderListItemResult.setProfessionTypeName(nethpDoctorCombinedDTO.getProfessionTypeName());
//                diagOrderListItemResult.setStatus(nethpDoctorCombinedDTO.getStatus());
//                diagOrderListItemResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
//                diagOrderListItemResult.setDoctorName(nethpDoctorCombinedDTO.getDocName());
//            }
//            diagOrderListItemResult.setFirstDepartment(StringUtil.isBlank(queryDiagListDTO.getReceptionFirstDepartmentName()) ? queryDiagListDTO.getFirstDepartmentName() : queryDiagListDTO.getReceptionFirstDepartmentName());
//            diagOrderListItemResult.setSecondDepartment(StringUtil.isBlank(queryDiagListDTO.getReceptionSecondDepartmentName()) ? queryDiagListDTO.getSecondDepartmentName() : queryDiagListDTO.getReceptionSecondDepartmentName());
//            if (overSeas) {
//                DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(queryDiagListDTO.getSkuId());
//                if (doctorEnglishInfoEnum != null) {
//                    diagOrderListItemResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
//                    diagOrderListItemResult.setDoctorName(doctorEnglishInfoEnum.getDoctorName());
//                }
//            }
//            // 专家团队要展示团队名称
//            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(queryDiagListDTO.getDiagType())) {
//                String businessData = queryDiagListDTO.getBusinessData();
//                JSONObject jsonObject = JsonUtil.parseObject(businessData);
//                if (jsonObject != null) {
//                    diagOrderListItemResult.setDoctorName(jsonObject.get("teamName") != null? jsonObject.get("teamName").toString() : null);
//                }
//            }
//        }
//    }
//
//    /**
//     * 计算医生名称
//     */
//    private void calculateDoctorName(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, String virtualDoctorNameContent) {
//        DiagOrderStatusEnum diagOrderStatusEnum = DiagOrderStatusEnum.fromId(diagOrderListItemResult.getOrderStatus());
//        if (diagOrderStatusEnum == null){
//            return;
//        }
//        String code = diagOrderStatusEnum.getCode();
//        switch (code) {
//            case "waitPay":
//                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
//                break;
//            case "waitDiag":
//                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
//                break;
//            case "indiag":
//                diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
//                break;
//            case "finishDiag":
//                diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
//                break;
//            case "canceled":
//                diagOrderListItemResult.setDoctorName(ListConstants.DIAG_LIST_JD_DOCTOR_HELPER);
//                break;
//            case "inRefund":
//            case "finishRefund":
//                if (queryDiagListDTO.getReceptionDoctorId() != null) {
//                    diagOrderListItemResult.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
//                } else {
//                    diagOrderListItemResult.setDoctorName(ListConstants.DIAG_LIST_JD_DOCTOR_HELPER);
//                }
//                break;
//            case "inTriageDoctor":
//                diagOrderListItemResult.setDoctorName(virtualDoctorNameContent);
//                break;
//            default:
//                break;
//        }
//    }
//}
