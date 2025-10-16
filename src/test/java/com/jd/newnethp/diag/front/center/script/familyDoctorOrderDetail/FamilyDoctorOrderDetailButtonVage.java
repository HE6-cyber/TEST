package com.jd.newnethp.diag.front.center.script.familyDoctorOrderDetail;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.utils.DiagUtil;
import com.jd.newnethp.trade.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 服务包订单详情页-订单详情页 部分按钮信息
 */
public class FamilyDoctorOrderDetailButtonVage extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private ExecutorService orderDetailThreadPoolTaskExecutor;
    /**
     * 查询量表接口
     * https://joyspace.jd.com/pages/iiarpZiblxui3PPMCvFo
     * com.jd.health.scale.export.service.AnswerSheetExportService#pageAnswerSheet
     */
    static InvokeMeta scaleExportServiceJsf = new InvokeMeta();
    static {
        //生产别名：yf03_online    token:ab12wq21
        //预发别名：jdhyf    token:123456
        scaleExportServiceJsf.setAlias("yf03_online");
        scaleExportServiceJsf.setTimeout(300);
        scaleExportServiceJsf.setToken("ab12wq21");
        scaleExportServiceJsf.setInterfaceId("com.jd.health.scale.export.service.ScaleExportService");
    }
    /**
     * 查询答卷接口
     * https://joyspace.jd.com/pages/iiarpZiblxui3PPMCvFo
     * com.jd.health.scale.export.service.AnswerSheetExportService#queryAnswerSheet
     */
    static InvokeMeta answerSheetExportServiceJsf = new InvokeMeta();
    static {
        //生产别名：yf03_online    token:ab12wq21
        //预发别名：jdhyf    token:123456
        answerSheetExportServiceJsf.setAlias("yf03_online");
        answerSheetExportServiceJsf.setTimeout(300);
        answerSheetExportServiceJsf.setToken("ab12wq21");
        answerSheetExportServiceJsf.setInterfaceId("com.jd.health.scale.export.service.AnswerSheetExportService");
    }
    @Value('${ducc-env}')
    private String env;
    private static List<Integer> DIAGTYPE_LIST = Arrays.asList(40031);
    private static List<Integer> BUSINESSSCENE_LIST = Arrays.asList(206,289);

    @Override
    public Object run(Binding binding) {

        logger.info("FamilyDoctorOrderDetailButtonVage-->buildOrderDetailInfo inter");
        try {
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("FamilyDoctorOrderDetailButtonVage paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            HashMap<String, Object> mapOrderDetailContextDTO = (HashMap<String, Object>) paramObj;
            OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) mapOrderDetailContextDTO.get("orderDetailContextDTO");
            logger.info("FamilyDoctorOrderDetailButtonVage orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
            //设置问诊单订单详情页底部按钮
            JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
            this.setButtonList(orderDetailContextDTO,actuator);
        } catch (Exception e) {
            logger.error("FamilyDoctorOrderDetailButtonVage#buildOrderDetailInfo error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILBUTTONSERVICEIMPL_BUILDORDERDETAILINFO_ERROR, String.format("FamilyDoctorOrderPharmacistVage error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private void setButtonList(OrderDetailContextDTO result,JsfActuator actuator) {
        List<Future<DiagButtonDTO>> futureList = new ArrayList();
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonDel(result))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonLookReport(result,actuator))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonGoCePing(result,actuator))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonAgainJoin(result,actuator))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonCancelOrder(result))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonLookFaPiao(result))));
        futureList.add(orderDetailThreadPoolTaskExecutor.submit(FrontCallable.get(() -> buttonToPay(result))));
        Map<String, Object> map = result.getFamilyCardResult().getExtendMap();
        List list = new ArrayList();
        for (Future future: futureList) {
            try {
                DiagButtonDTO buttonDTO = (DiagButtonDTO) future.get(300, TimeUnit.MILLISECONDS);
                if (buttonDTO != null){
                    list.add(buttonDTO);
                }
            } catch (Exception e) {
                logger.error("FamilyDoctorOrderDetailButtonVage -> setButtonList --> future.get", e);
            }
        }
        if (CollectionUtil.isNotEmpty(list)){
            map.put("buttonList",list);
        }
    }

    /**
     * 删除按钮
     * @return
     */
    private DiagButtonDTO buttonDel(OrderDetailContextDTO result) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())){
            return null;
        }
        //已支付 || 已退款 || 已取消
        if (PayStatusEnum.PAID.getPayStatus().equals(diagInfo.getPayStatus())
                || PayStatusEnum.REFUND.getPayStatus().equals(diagInfo.getPayStatus())
                || CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonDel01");
            buttonDTO.setButtonString("删除");
            buttonDTO.setButtonType(2);
            return buttonDTO;
        }
        return null;
    }
    /**
     * 查看报告按钮
     * @param result
     * @return
     */
    private DiagButtonDTO buttonLookReport(OrderDetailContextDTO result,JsfActuator actuator) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())){
            return null;
        }
        if (!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())){
            return null;
        }
        JSONObject json = queryAnswerSheet(diagInfo.getPlatformDiagId(),actuator);
        if (json == null){
            return null;
        }
        Long answerSheetId = json.getLong("answerSheetId");
        Long scaleId = json.getLong("scaleId");
        if (Integer.valueOf(2).equals(json.get("answerStatus")) && answerSheetId != null && scaleId != null){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonLookReport01");
            buttonDTO.setButtonString("查看报告");
            buttonDTO.setButtonType(1);
            buttonDTO.setUrl("https://"+getDomain()+"/ScaleResult?sheetId="+answerSheetId+"&scaleId="+scaleId+"&appUnid="+getAppUnid());

            String businessData = diagInfo.getBusinessData();
            if (StringUtil.isNotBlank(businessData)) {
                JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                // 精品测评根据订单上的数据替换链接
                if (businessDataJson.containsKey("funAssessment") && Objects.equals("emotion", businessDataJson.getString("funAssessment"))) {
                    buttonDTO.setUrl("https://"+getDomain3()+"/fun-assessment/underwater/result?answerSheetId=" + answerSheetId);
                }
            }
            return buttonDTO;
        }
        return null;
    }

    private String getAppUnid(){
        String appUnid = "jd-health-scale";
        if(Objects.equals(env, "yfb")){
            appUnid = "jd-health-scale";
        }
        return appUnid;
    }
    private String getDomain(){
        String domain = "scale.jd.com";
        if(Objects.equals(env, "yfb")){
            domain = "scale-beta1.jd.com";
        }
        return domain;
    }

    private String getDomain2(){
        String domain = "scale.healthjd.com";
        if(Objects.equals(env, "yfb")){
            domain = "scale-beta.healthjd.com";
        }
        return domain;
    }

    private String getDomain3(){
        String domain = "laputa.jd.com";
        if(Objects.equals(env, "yfb")){
            domain = "laputa-yf.jd.com";
        }
        return domain;
    }


    private JSONObject queryAnswerSheet(Long diagId,JsfActuator actuator) {
        if (diagId == null){
            return null;
        }
        String[] paramTypeArr = new String[]{"com.jd.health.scale.export.param.AnswerSheetParam", "com.jd.health.scale.export.param.TenantParam"};
        Object[] paramArr = new Object[2];
        Map<String, Object> answerSheetParam = new HashMap<>();
        answerSheetParam.put("diagId", diagId);
        Map<String, Object> tenantParam = new HashMap<>();
        tenantParam.put("appUnid",getAppUnid());
        paramArr[0] = answerSheetParam;
        paramArr[1] = tenantParam;
        // 构造参数
        Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(answerSheetExportServiceJsf,"queryAnswerSheet",paramTypeArr,paramArr);
        logger.info("FamilyDoctorOrderDetailButtonVage->queryAnswerSheet|jsfRes={}", JsonUtil.toJSONString(jsfRes));
        if (MapUtils.isNotEmpty(jsfRes) && Objects.nonNull(jsfRes.get("data"))){
            JSONObject json = JsonUtil.parseObject(JsonUtil.toJSONString(jsfRes.get("data")));
            return json;
        }
        Profiler.businessAlarm("UmpCustom_FamilyDoctorOrderDetailButtonVage_excuteScript_error", String.format("FamilyDoctorOrderDetailButtonVage->queryAnswerSheet|logid=%s，diagId=%s,jsfRes=%s", MDC.get(SystemConstant.RX_LOGID), diagId,JsonUtil.toJSONString(jsfRes)));
        return null;
    }
    /**
     * 去测评按钮
     * @param result
     * @return
     */
    private DiagButtonDTO buttonGoCePing(OrderDetailContextDTO result,JsfActuator actuator) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())){
            return null;
        }
        if (!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())){
            return null;
        }
        JSONObject json = queryAnswerSheet(diagInfo.getPlatformDiagId(),actuator);
        if (json == null){
            return null;
        }
        Long answerSheetId = json.getLong("answerSheetId");
        Long scaleId = json.getLong("scaleId");
        if (Arrays.asList(0,1).contains(json.get("answerStatus")) && answerSheetId != null && scaleId != null){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonGoCePing01");
            buttonDTO.setButtonString("去测评");
            buttonDTO.setButtonType(1);
            buttonDTO.setUrl("https://"+getDomain()+"/Main?sheetId="+answerSheetId+"&scaleId="+scaleId+"&appUnid="+getAppUnid());

            String businessData = diagInfo.getBusinessData();
            if (StringUtil.isNotBlank(businessData)) {
                JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                // 精品测评根据订单上的数据替换链接
                if (businessDataJson.containsKey("funAssessment") && Objects.equals("emotion", businessDataJson.getString("funAssessment"))) {
                    buttonDTO.setUrl("https://"+getDomain3()+"/fun-assessment/underwater/details?scaleId=" + scaleId);
                }
            }
            return buttonDTO;
        }
        return null;
    }
    /**
     * 再次加入按钮
     * @param result
     * @return
     */
    private DiagButtonDTO buttonAgainJoin(OrderDetailContextDTO result,JsfActuator actuator) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())){
            return null;
        }
        String scaleId = DiagUtil.getScaleId(diagInfo);
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus()) && isScaleValid(scaleId,actuator)){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonAgainJoin01");
            buttonDTO.setButtonString("再次加入");
            buttonDTO.setButtonType(1);
            buttonDTO.setUrl("https://"+getDomain2()+"/Details?scaleId="+scaleId);

            String businessData = diagInfo.getBusinessData();
            if (StringUtil.isNotBlank(businessData)) {
                JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                // 精品测评根据订单上的数据替换链接
                if (businessDataJson.containsKey("funAssessment") && Objects.equals("emotion", businessDataJson.getString("funAssessment"))) {
                    buttonDTO.setUrl("https://"+getDomain3()+"/fun-assessment/underwater/index?scaleId=" + scaleId);
                }
            }

            return buttonDTO;
        }
        return null;
    }


    private boolean isScaleValid(String scaleId,JsfActuator actuator) {
        if (StringUtil.isEmpty(scaleId)){
            return false;
        }
        String[] paramTypeArr = new String[]{"com.jd.health.scale.export.param.ScaleInfoParam", "com.jd.health.scale.export.param.TenantParam"};
        Object[] paramArr = new Object[2];
        Map<String, Object> scaleInfoParam = new HashMap<>();
        scaleInfoParam.put("scaleId", scaleId);
        Map<String, Object> tenantParam = new HashMap<>();
        tenantParam.put("appUnid",getAppUnid());
        paramArr[0] = scaleInfoParam;
        paramArr[1] = tenantParam;
        // 构造参数
        Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(scaleExportServiceJsf,"queryScaleInfo",paramTypeArr,paramArr);
        logger.info("FamilyDoctorOrderDetailButtonVage->isScaleValid|jsfRes={}", JsonUtil.toJSONString(jsfRes));
        if (MapUtils.isNotEmpty(jsfRes) && Objects.nonNull(jsfRes.get("data"))){
            JSONObject json = JsonUtil.parseObject(JsonUtil.toJSONString(jsfRes.get("data")));
            if (Integer.valueOf(2).equals(json.get("pubStatus"))){
                return true;
            }
        }
        if (MapUtils.isNotEmpty(jsfRes) && Objects.isNull(jsfRes.get("data"))){
            Profiler.businessAlarm("UmpCustom_FamilyDoctorOrderDetailButtonVage_excuteScript_error", String.format("FamilyDoctorOrderDetailButtonVage->isScaleValid|logid=%s,scaleId=%s,jsfRes=%s", MDC.get(SystemConstant.RX_LOGID),scaleId, JsonUtil.toJSONString(jsfRes)));
        }
        return false;
    }
    /**
     * 去支付按钮
     * @param result
     * @return
     */
    private DiagButtonDTO buttonToPay(OrderDetailContextDTO result) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())){
            return null;
        }
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfo.getPayStatus())
                && (CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfo.getCancelStatus()) || CancelStatusEnum.CANCEL_FAILED.getCancelStatus().equals(diagInfo.getCancelStatus()))){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonToPay01");
            buttonDTO.setButtonString("去支付");
            buttonDTO.setButtonType(2);
            return buttonDTO;
        }
        return null;
    }
    /**
     * 取消订单按钮
     * @param result
     * @return
     */
    private DiagButtonDTO buttonCancelOrder(OrderDetailContextDTO result) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())
                && !(diagInfo.getInnerBusinessDataInfo() != null && BUSINESSSCENE_LIST.contains(diagInfo.getInnerBusinessDataInfo().getBusinessScene()))){
            return null;
        }
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfo.getPayStatus())
                && (CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfo.getCancelStatus()) || CancelStatusEnum.CANCEL_FAILED.getCancelStatus().equals(diagInfo.getCancelStatus()))){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonCancelOrder01");
            buttonDTO.setButtonString("取消订单");
            buttonDTO.setButtonType(2);
            return buttonDTO;
        }
        return null;
    }
    /**
     * 查看发票按钮
     * https://invoice-m.jd.com/ivcCenterDetail.html?orderId=266760505101&tagStr=zKDIzODM0MSMxNDkyIzEzNSMxIzUjNSMzIzE2ODA3OTU5NTQwMDAjMCkoMDAwMCMwIzMjMCMwIzApKDApKDIp
     * @param result
     * @return
     */
    private DiagButtonDTO buttonLookFaPiao(OrderDetailContextDTO result) {
        NethpDiagInfo diagInfo = result.getNethpDiagInfo();
        if (!DIAGTYPE_LIST.contains(diagInfo.getDiagType())
                && !(diagInfo.getInnerBusinessDataInfo() != null && BUSINESSSCENE_LIST.contains(diagInfo.getInnerBusinessDataInfo().getBusinessScene()))){
            return null;
        }
        String invoiceUrl = result.getFamilyCardResult().getInvoiceUrl();
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus()) && StringUtil.isNotEmpty(invoiceUrl)){
            DiagButtonDTO buttonDTO = new DiagButtonDTO();
            buttonDTO.setButtonId("order-buttonLookFaPiao01");
            buttonDTO.setButtonString("查看发票");
            buttonDTO.setButtonType(1);
            buttonDTO.setUrl(invoiceUrl);
            return buttonDTO;
        }
        return null;
    }
}
