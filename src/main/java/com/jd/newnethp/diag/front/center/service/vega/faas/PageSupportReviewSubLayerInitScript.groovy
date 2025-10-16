package com.jd.newnethp.diag.front.center.service.vega.faas

import com.alibaba.fastjson.JSONObject
import com.jd.jsf.gd.util.JsonUtils
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.ReviewDiagExportServiceRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.slf4j.Logger
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 是否展示复诊日历提醒浮层
 * @author zhangyafeng1
 * @date 2023-05-10 10:46
 */
class PageSupportReviewSubLayerInitScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportReviewSubLayerInitScript.class);
    private static final String AB_NAME = "ImReviewSubLayerDialog";
    private static Set<Integer> needGrayDiagTypeSet = new HashSet<>();
    static {
        needGrayDiagTypeSet.add(10005);
        needGrayDiagTypeSet.add(10007);
    }
    // 是否开启灰度实验 true：开启，false：关闭
    private static final boolean GRAY_ENABLED = true;

//    @Autowired
//    private ReviewDiagExportServiceRpc reviewDiagExportServiceRpc;
//    @Autowired
//    private GrayscaleService grayscaleService;

    @Override
    Object run(Binding binding) {
        ReviewDiagExportServiceRpc reviewDiagExportServiceRpc = SpringContextHolder.getBean(ReviewDiagExportServiceRpc.class);
        GrayscaleService grayscaleService = SpringContextHolder.getBean(GrayscaleService.class);
        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
        logger.info("PageSupportReviewSubLayerInitScript#run->param:{}", pageSupportContextJsonObject.toJSONString());

        Map<String, Object> ctxParam = (Map<String, Object>) pageSupportContextJsonObject.get("contextParam");
        Object diagInfoObj = ctxParam.get(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO);
        if (Objects.isNull(diagInfoObj)) {
            logger.info("PageSupportReviewSubLayerInitScript#run->上下文中未获取到问诊单信息2");
            return;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(JsonUtil.toJSONString(diagInfoObj), DiagInfoDTO.class);
        Long diagId = diagInfo.getPlatformDiagId();
        String sid = StringUtil.isNotBlank(diagInfo.getSid()) ? diagInfo.getSid() : diagInfo.getGid();
        String rxDataStr = reviewDiagExportServiceRpc.queryReviewDiaglayer(diagId, sid);
        if (StringUtil.isBlank(rxDataStr)) {
            logger.info("PageSupportReviewSubLayerInitScript#run->rxDataStr is null");
            return;
        }
        JSONObject rxDataJson = null;
        try {
            // 由于reviewDiagExportServiceRpc.queryReviewDiaglayer(diagId, sid);返回的是字符串，防止返回的不是个对象报错，这里catch一下，如果不是对象告警并直接返回
            rxDataJson = JsonUtil.parseObject(rxDataStr);
        } catch(Exception e) {
            logger.error("PageSupportReviewSubLayerInitScript#run->rxDataStr不是对象，sid:{}, diagId:{}，rxDataStr：{}", sid, diagId, rxDataStr);
            Profiler.businessAlarm("netnethpfront_PageSupportReviewSubLayerInitScript_script_ump_customized_error", "是否展示复诊日历提醒浮层,处方侧接口返回的字符串不是对象,traceId:"+ MDC.get("PFTID"));
            return ;
        }
        // 从处方返回的结果中取得是否应该展示横条的标识，true为展示 需要返回rxDataJson
        Boolean pushFlag = rxDataJson.getBoolean("pushFlag");
        if (Objects.isNull(pushFlag) || Objects.equals(Boolean.FALSE, pushFlag)) {
            // 返回结果为不展示横条，直接返回，阻断代码执行
            return ;
        }
        // 处方返回的结果为展示横条，继续走实验，先取得diagType，检查是否需要进行实验
        Integer diagType = rxDataJson.getInteger("diagType");
        if (Objects.isNull(diagType)) {
            Profiler.businessAlarm("netnethpfront_PageSupportReviewSubLayerInitScript_script_ump_customized_error", "是否展示复诊日历提醒浮层,处方侧接口未返回diagType,traceId:"+ MDC.get("PFTID"));
            // 处方没有返回结果中没有diagType，无法进行后续实验，报警、并直接返回
            return ;
        }

        // 命中了指定的diagType时，对用户进行实验切量
        if (GRAY_ENABLED && needGrayDiagTypeSet.contains(diagType)) {
            // 调用实验，获取实验结果
            PageTouchstoneResult result = grayscaleService.pageTouchstone(diagInfo.getUserPin(), AB_NAME, null, false)
            logger.info("PageSupportReviewSubLayerInitScript#run->grayresult:{}", JsonUtil.toJSONString(result));
            if (!result.getGrayscaleResultBool()) {
                // 实验结果为不切量，直接结束，不返回数据
                return ;
            }
        }
        // 实验未阻断流程，继续处理
//        ctxParam.put(PageSupportConstant.RX_REVIEW_LAYER_DATA, rxDataJson);
        Map result = new HashMap();
        result.put(PageSupportConstant.RX_REVIEW_LAYER_DATA, rxDataJson);
        logger.info("PageSupportReviewSubLayerInitScript#run->result:{}", JsonUtil.toJSONString(result))
        return result;
    }
}
