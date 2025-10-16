package com.jd.newnethp.diag.front.center.script.pagesupport

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.slf4j.MDC

import java.util.concurrent.*

/**
 * AI猜你想问组件，非医配置了ai猜你想问且运营没配置时要确认ai能返回猜你想问，否则露出了猜你想问按钮点不动
 * @author zhangyafeng1
 * @date 2023-04-25 01:34
 */
class PageSupportAiGuessAskInitScript extends SingletonScript {
    @JsfActuator(export = "com.jd.nethp.model.center.export.service.RecommendExport", alias = 'yanfa03_online', token = '12345666')
    private JsfActuatorProxy jsfResourceActuatorForDiag;
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportAiGuessAskInitScript.class);

    @Override
    public Object run(Binding binding) {
        logger.info("PageSupportAiGuessAskInitScript->run->pin1:{},开始执行, param:{}", binding.getVariable("param"));
        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
        logger.info("PageSupportAiGuessAskInitScript->run->pin2:{}, pageSupportContext:{}", pageSupportContext.getUserPin(), JsonUtil.toJSONString(pageSupportContext));
        // 是否开启了ai猜你想问 值为1代表开启了ai猜你想问
        String aiGuessAsk = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class);
        logger.info("PageSupportAiGuessAskInitScript->run->pin3:{}, aiGuessAsk:{}", pageSupportContext.getUserPin(), aiGuessAsk);
        // 有人工配置的猜你想问
        Boolean havaGuessAsk = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
        logger.info("PageSupportAiGuessAskInitScript->run->pin4:{}, havaGuessAsk:{}", pageSupportContext.getUserPin(), havaGuessAsk);
        logger.info("PageSupportAiGuessAskInitScript->run->pin5:{}, aiGuessAsk:{}, havaGuessAsk:{}, judge:{}", pageSupportContext.getUserPin(), aiGuessAsk, havaGuessAsk, (Objects.equals(aiGuessAsk, "1") && !BooleanUtils.toBoolean(havaGuessAsk)));
        Map<String, String> map = new HashMap<>();
        // 当开启了ai猜你想问 且 人工没配置猜你想问时，需要真正调用一下ai猜你想问的接口，看看是否确实有猜你想问，没有的话不能出猜你想问按钮
        // 之所以要判断 人工没配置猜你想问时 这个条件，原因是点击猜你想问按钮后会优先查ai，ai不返回就会查人工配置的猜你想问，所以一定会返回猜你想问的数据，按钮能点击
        if (Objects.equals(aiGuessAsk, "1") && !BooleanUtils.toBoolean(havaGuessAsk)) {
            // 调用一下ai猜你想问接口，看看能不能返回猜你想问，rpc返回有结果代表有猜你想问，在上下文中放入一个新的标识
            Boolean havaAiGuessAsk = aysncCallAiGuessAskRpc(pageSupportContext);
            logger.info("PageSupportAiGuessAskInitScript->run->pin6:{}, aiGuessAsk:{}, havaGuessAsk:{}, havaAiGuessAsk:{}", pageSupportContext.getUserPin(), aiGuessAsk, havaGuessAsk, havaAiGuessAsk);
            if (BooleanUtils.toBoolean(havaAiGuessAsk)) {
                logger.info("PageSupportAiGuessAskInitScript->run->pin6.5:{}, aiGuessAsk:{}, havaGuessAsk:{}, havaAiGuessAsk:{}", pageSupportContext.getUserPin(), aiGuessAsk, havaGuessAsk, havaAiGuessAsk);
                // AI 猜你想问接口能返回猜你想问数据，返回guessAskQueryTypeReal值为1，在im的组件配置中的猜你想问按钮增加guessAskQueryTypeReal为1条件作为猜你想问按钮的露出规则
                map.put("guessAskQueryTypeReal", "1");
            }
        } else {
            logger.info("PageSupportAiGuessAskInitScript->run->pin6.6:{}, aiGuessAsk:{}, havaGuessAsk:{}", pageSupportContext.getUserPin(), aiGuessAsk, havaGuessAsk);
            map.put("guessAskQueryTypeReal", "2");
        }
        return map;
    }
    // 异步调用rpc，快速超时失败
    private Boolean aysncCallAiGuessAskRpc(PageSupportContext pageSupportContext) {
        // 启动一个线程池，避免ai猜你想问接口超时夯住线程
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> future = executorService.submit(new Callable<Boolean>() {
                @Override
                public Boolean call() throws Exception {
                    return callAiGuessAskRpc(pageSupportContext);
                }
            });

            try {
                // 500毫秒超时
                Boolean callAiGuessAskRes = future.get(200, TimeUnit.MILLISECONDS);
                logger.info("PageSupportAiGuessAskInitScript->run|callAiGuessAskRes:{}", callAiGuessAskRes);
                return callAiGuessAskRes;
            } catch (Exception e) {
                Profiler.businessAlarm("PageSupportAiGuessAskInitScript_ump_customized_error", "调用ai猜你想问接口超时logid:" + MDC.get("logId"));
                logger.info("PageSupportAiGuessAskInitScript->run|超时了");
                // 超时
                return false;
            }
        } finally {
            executorService.shutdown();
        }
    }

    // 调用ai猜你想问接口 https://cf.jd.com/pages/viewpage.action?pageId=1118969162
    private Boolean callAiGuessAskRpc(PageSupportContext pageSupportContext) {
        // 参数类型
        String[] parameterTypes = new String[]{"java.lang.String","java.util.Map"};
        // 参数对象
        Map param = aiGusessAskParam(pageSupportContext);
        Object[] args = new Object[]{param.get("useScene"), param};
        logger.info("PageSupportAiGuessAskInitScript->run->pin7:{}, param:{}, args:{}", pageSupportContext.getUserPin(), JsonUtil.toJSONString(param), JsonUtil.toJSONString(args));

        Object jsfResultObj = jsfResourceActuatorForDiag.generalizationInvoke("recommend", parameterTypes, args);
        if (Objects.isNull(jsfResultObj)) {
            return false;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject data = jsonObject.getJSONObject("data");
        if (Objects.nonNull(data) && Objects.nonNull(data.getInteger("recommendSize")) && (data.getInteger("recommendSize") > 0)) {
            // 从data取出本次推荐的数量，如果本次推荐的数量大于0，说明ai猜你想问有数据
            return true;
        }
        return false;
    }

    // 构造ai猜你想问接口参数 https://cf.jd.com/pages/viewpage.action?pageId=1118969162
    private Map aiGusessAskParam(PageSupportContext pageSupportContext){
        Map map = new HashMap();

        InnerBusinessData innerBusinessData = pageSupportContext.find("innerBusinessData", InnerBusinessData.class);
        logger.info("PageSupportAiGuessAskInitScript->run->pin8:{}, innerBusinessData:{}", pageSupportContext.getUserPin(), JsonUtil.toJSONString(innerBusinessData));
        JSONObject businessData = pageSupportContext.find("businessData", JSONObject.class);
        logger.info("PageSupportAiGuessAskInitScript->run->pin9:{}, businessData:{}", pageSupportContext.getUserPin(), JsonUtil.toJSONString(businessData));

        Long skudId = null;
        if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getDrugCommodityInfoInnerData())) {
            skudId = innerBusinessData.getDrugCommodityInfoInnerData().getSkudId();
            map.put("firstCatalogId", innerBusinessData.getDrugCommodityInfoInnerData().getCategory_1());
        }
        // 获取物料
        String material = businessData.getString("material");

        if (Objects.isNull(skudId) && StringUtil.isBlank(material)) {
            map.put("useScene", "guessAskNoTopic");
        } else {
            map.put("useScene", "guessAsk");
        }
        map.put("pin", pageSupportContext.getUserPin());
        map.put("deviceNo", "");
        // 期望的推荐词数量
        map.put("recommendCount", 20);
        // 按字段名推测应该是翻页数量
        map.put("scrollNum", 2);
        // 0代表非医推荐
        map.put("professionId", 0);
        if (Objects.nonNull(skudId)) {
            map.put("skuId", skudId);
            map.put("sceneSource", "drugSkuId");
            map.put("query", String.valueOf(skudId));
        } else if (StringUtil.isNotBlank(material)) {
            map.put("sceneSource", "query");
            map.put("query", material);
        } else {
            map.put("sceneSource", "other");
            map.put("query", "askDoc10003");
        }
        return map;
    }


}
