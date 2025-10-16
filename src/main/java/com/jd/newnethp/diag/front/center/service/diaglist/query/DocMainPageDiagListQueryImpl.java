package com.jd.newnethp.diag.front.center.service.diaglist.query;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.PatientAgeUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListDuccConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.modulequery.ListDataQuerier;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 医生主页-问诊单列表
 * @author chenweixu3
 * @date 2023/3/30 10:23 AM
 **/
@Slf4j
@Service("docMainPageDiagListQuery")
public class DocMainPageDiagListQueryImpl implements ListDataQuerier {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;

    @Override
    @JProfiler(jKey = "ListDataQuerier.diagList.DocMainPageDiagListQueryImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void ListDataQuery(BeanConfig beanConfig, ListBaseContext context) {
        log.debug("DocMainPageDiagListQueryImpl#ListDataQuery -> beanConfig={}, context={}", JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        DiagOrderListParam requestParam = (DiagOrderListParam) context.getContextParam().get("requestParam");
        QueryDoctorPatientDiagParam queryDoctorPatientDiagParam = new QueryDoctorPatientDiagParam();
        queryDoctorPatientDiagParam.setDoctorId(requestParam.getDoctorId());
        queryDoctorPatientDiagParam.setUserPin(requestParam.getUserPin());
        queryDoctorPatientDiagParam.setType(requestParam.getType());
        List<QueryDiagListDTO> queryDiagListDTOS = diagInfoQueryExportRpc.queryDiagInfoList(queryDoctorPatientDiagParam);
        if (CollectionUtil.isEmpty(queryDiagListDTOS)) {
            log.info("DocMainPageDiagListQueryImpl#queryList -> queryDiagListDTOS is empty");
            return;
        }
        // 将查询结果放入上下文
        putQueryResultData(context, beanConfig.getBeanName(), queryDiagListDTOS);
        // 将查询结果转换后放入上下文
        putProcessResultData(context, beanConfig.getBeanName(), queryDiagListDTOS);
    }

    private void putQueryResultData(ListBaseContext context, String queryBean, List<QueryDiagListDTO> dataList) {
        if (CollectionUtil.isEmpty(dataList)) {
            log.info("DocMainPageDiagListQueryImpl#putQueryResultData -> dataList is empty");
            return;
        }
        Map<String, Object> queryResultMap = new HashMap<>();
        for (QueryDiagListDTO item : dataList) {
            queryResultMap.put(item.getPlatformDiagId() + "", item);
        }
        log.info("DocMainPageDiagListQueryImpl#putQueryResultData -> queryResultData={}", JsonUtil.toJSONString(queryResultMap));
        context.putQueryResultData(queryBean, queryResultMap);
    }

    private void putProcessResultData(ListBaseContext context, String queryBean, List<QueryDiagListDTO> dataList) {
        if (CollectionUtil.isEmpty(dataList)) {
            log.info("DocMainPageDiagListQueryImpl#putProcessResultData -> dataList is empty");
            return;
        }
        List<Object> resultData = new ArrayList<>(dataList.size());
        for (QueryDiagListDTO item : dataList) {
            DiagOrderListItemResult diagOrderListItemResult = new DiagOrderListItemResult();
            diagOrderListItemResult.setDiagId(item.getPlatformDiagId());
            diagOrderListItemResult.setOrderId(item.getOrderId());
            diagOrderListItemResult.setDiagStatus(item.getDiagnoseStatus());
            diagOrderListItemResult.setPayStatus(item.getPayStatus());
            diagOrderListItemResult.setCancelStatus(item.getCancelStatus());
            diagOrderListItemResult.setCancelReason(item.getCancelReason());
            diagOrderListItemResult.setCancelCode(item.getCancelCode());
            diagOrderListItemResult.setDiagnoseStatus(item.getDiagnoseStatus());
            diagOrderListItemResult.setDoctorId(item.getReceptionDoctorId() != null ? item.getReceptionDoctorId() : item.getDoctorId());
            diagOrderListItemResult.setServiceType(item.getServiceType());
            diagOrderListItemResult.setBusinessType(item.getBusinessType());
            diagOrderListItemResult.setDiagType(item.getDiagType());
            diagOrderListItemResult.setSource(item.getSubsystemDiagSource());
            diagOrderListItemResult.setOrderDueSum(item.getOrderDueSum());
            diagOrderListItemResult.setOrderSum(item.getOrderSum());
            diagOrderListItemResult.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(item.getDiseaseDesc(), "loadResult_desc"));
            if (StringUtil.isBlank(item.getDiseaseDesc())){
                diagOrderListItemResult.setDiseaseDesc("待补充");
            }
            if (StringUtil.isNotBlank(item.getOrderTime())) {
                Date orderTime = new Date(Long.parseLong(item.getOrderTime()));
                diagOrderListItemResult.setOriginalOrderTime(DateFormatUtils.format(orderTime, "yyyy-MM-dd HH:mm:ss"));
                diagOrderListItemResult.setShowOrderTime(DateFormatUtils.format(orderTime, "yyyy.MM.dd HH:mm"));
                diagOrderListItemResult.setOrderTime(orderTime);
                if (orderTime.after(listDuccConfigManager.getStaticInvoiceStartDate())) {
                    diagOrderListItemResult.setCheckInvoice(Boolean.TRUE);
                }
                if (StringUtil.isNotBlank(item.getPatientBirthday())) {
                    Date patientBirthday = new Date(Long.parseLong(item.getPatientBirthday()));
                    diagOrderListItemResult.setPatientAge(DateUtils.birthdayToAge(patientBirthday, orderTime));
                    InnerBusinessData innerBusinessData = JsonUtil.parseObject(item.getInnerBusinessData(), InnerBusinessData.class);
                    if (innerBusinessData != null) {
                        diagOrderListItemResult.setBusinessScene(innerBusinessData.getBusinessScene());
                        if (BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene())) {
                            diagOrderListItemResult.setPatientAge(PatientAgeUtil.englishAgeString(patientBirthday, orderTime));
                        }
                    }
                }
            }
            if (StringUtil.isNotBlank(item.getAppointmentTime())) {
                Date appointmentTime = new Date(Long.parseLong(item.getAppointmentTime()));
                diagOrderListItemResult.setOriginalAppointmentTime(DateFormatUtils.format(appointmentTime, "yyyy-MM-dd HH:mm:ss"));
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (EEEE) HH:mm");
                String strAppointmentTime = sdf.format(appointmentTime);
                diagOrderListItemResult.setShowAppointmentTime(strAppointmentTime.replace("星期", "周"));
            }
            diagOrderListItemResult.setVenderId(item.getVenderId());
            diagOrderListItemResult.setTenantType(item.getTenantType());
            diagOrderListItemResult.setPatientName(item.getPatientName());
            diagOrderListItemResult.setPatientSex(item.getPatientSex());
            diagOrderListItemResult.setBusinessData(item.getBusinessData());
            Map<String, String> urlMap = new HashMap<>();
            String jumpUrlConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_JUMP_URL, "");
            if (StringUtil.isNotBlank(jumpUrlConfigStr)) {
                JSONObject jumpUrlConfigJson = JsonUtil.parseObject(jumpUrlConfigStr);
                if (Objects.nonNull(jumpUrlConfigJson)) {
                    JSONObject paramJsonObj = new JSONObject();
                    paramJsonObj.put("queryDiagListDTO", item);
                    paramJsonObj.put("diagOrderListItemResult", diagOrderListItemResult);
                    paramJsonObj.put("businessData", JsonUtil.parseObject(item.getBusinessData()));
                    paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(item.getInnerBusinessData()));
                    if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                        urlMap.put(
                                DiagListJumpUrlEnum.EVALUATE_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(
                                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DOCTOR_EVALUATE_URL.getKey()),
                                        paramJsonObj.toJSONString()
                                )
                        );
                    } else {
                        urlMap.put(
                                DiagListJumpUrlEnum.EVALUATE_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(
                                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.EVALUATE_URL.getKey()),
                                        paramJsonObj.toJSONString()
                                )
                        );
                    }
                }
            }
            diagOrderListItemResult.getExtendInfo().putAll(urlMap);
            resultData.add(diagOrderListItemResult);
        }
        log.info("DocMainPageDiagListQueryImpl#putProcessResultData -> resultData={}", JsonUtil.toJSONString(resultData));
        context.putProcessResultData(queryBean, resultData);
    }

}