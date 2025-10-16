package com.jd.newnethp.diag.front.center.script.prediag;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.utils.DiagUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.pay.PayDiagOrderExportParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * 获取支付后回跳链接
 */
public class FrontFassGetAfterPaymentBackUrl extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Value('${ducc-env}')
    private String env;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetAfterPaymentBackUrl script new binging={}", JsonUtil.toJSONString(binding));

        if (Objects.isNull(binding.getVariable("payDiagOrderExportParam")) || Objects.isNull(binding.getVariable("body"))) {
            logger.error("FrontFassGetAfterPaymentBackUrl script payDiagOrderExportParam is null or body is null");
            return null;
        }
        PayDiagOrderExportParam payDiagOrderExportParam = (PayDiagOrderExportParam) binding.getVariable("payDiagOrderExportParam");
        logger.info("FrontFassGetAfterPaymentBackUrl script payDiagOrderExportParam={}", JsonUtil.toJSONString(payDiagOrderExportParam));

        Map<String, Object> bodyMap = JsonUtil.parseObject(binding.getVariable("body").toString(), Map.class) ;
        if (MapUtils.isEmpty(bodyMap) || Objects.isNull(bodyMap.get("diagId"))) {
            logger.error("FrontFassGetAfterPaymentBackUrl script diagId is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassGetAfterPaymentBackUrl_ERROR, String.format("获取支付后回跳链接异常, bodyMap=%s, logId=%s", JsonUtil.toJSONString(bodyMap), MDC.get(SystemConstant.RX_LOGID)));
            return null;
        }
        logger.info("FrontFassGetAfterPaymentBackUrl script -> diagId={}", bodyMap.get("diagId"));
        DiagInfoDTO diagInfo = diagDetailInfoRpc.queryDiagInfoByDiagId(payDiagOrderExportParam.getUserPin(), (Long) bodyMap.get("diagId"));
        if (Objects.isNull(diagInfo) || Objects.isNull(diagInfo.getDiagType()) || !Arrays.asList(20000,30000,40031).contains(diagInfo.getDiagType())) {
            logger.info("FrontFassGetAfterPaymentBackUrl script 不满足处理逻辑，diagInfo={}", JsonUtil.toJSONString(diagInfo));
            return null;
        }
        String backUrl = null;
        Integer diagType = diagInfo.getDiagType();
        switch (diagType){
            case 20000 :
            case 30000 : backUrl = "https://im.healthjd.com/im/?isNeedToast=1&diagId="+bodyMap.get("diagId").toString(); break;
            // 测评量表 40031，支付成功后跳转至对应答题详情链接
            case 40031 :
                NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
                BeanUtil.copyProperties(diagInfo, nethpDiagInfo);
                String scaleId = DiagUtil.getScaleId(nethpDiagInfo);
                if (StringUtil.isNotEmpty(scaleId)){

                    String temp = "https://"+getDomain()+"/Main?scaleId="+scaleId+"&appUnid="+getAppUnid();
                    try {
                        //https://laputa.healthjd.com/SKU-tabel-pay/skuTablePay/paySuccess
                        backUrl = "https://"+getLaputaDomain()+"/SKU-tabel-pay/skuTablePay/paySuccess?orderId="+diagInfo.getOrderId()+"&scaleBackUrl="+ URLEncoder.encode(temp, StandardCharsets.UTF_8.name());
                    }catch (Exception e){
                        logger.error("JdXkServiceImpl-->getSkuClickUrl-->EncodeUrlError!",e);
                    }
                };
                break;
            default : backUrl = null;break;
        }
        if (StringUtil.isEmpty(backUrl)){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassGetAfterPaymentBackUrl_ERROR, String.format("获取支付后回跳链接未匹配到对应backUrl, bodyMap=%s, logId=%s", JsonUtil.toJSONString(bodyMap), MDC.get(SystemConstant.RX_LOGID)));
            logger.info("FrontFassGetAfterPaymentBackUrl script 未匹配到对应backUrl，diagInfo={}", JsonUtil.toJSONString(diagInfo));
        }
        payDiagOrderExportParam.setBackUrl(backUrl);


        logger.info("FrontFassGetAfterPaymentBackUrl script set backUrl payDiagOrderExportParam={}", JsonUtil.toJSONString(payDiagOrderExportParam));
        return null;
    }

    private String getLaputaDomain() {
        String domain = "laputa.healthjd.com";
        if(Objects.equals(env, "yfb")){
            domain = "laputa-yf.healthjd.com";
        }
        return domain;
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
}
