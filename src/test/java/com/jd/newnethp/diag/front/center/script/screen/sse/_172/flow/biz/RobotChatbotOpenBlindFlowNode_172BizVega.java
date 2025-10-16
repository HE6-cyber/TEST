package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import com.alibaba.fastjson.JSONObject;
import com.jd.browse.history.domain.BrowseHistory;
import com.jd.coupon.client.domain.*;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.EsotericaCardCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.*;

/**
 * @ClassName RobotChatbotOpenBlindFlowNode_172BizVega
 * @Author gaoyanguo3
 * @Description 开盲盒
 * @Date 15:29 2025/7/15
 **/
public class RobotChatbotOpenBlindFlowNode_172BizVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private EsotericaCardCacheService esotericaCardCacheService;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotOpenBlindFlowNode_172BizVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            JSONObject bizCodeObj = listener.getVariable("customBiz", JSONObject.class);
            String putKeyType = bizCodeObj.getString("putKeyType");
            if (StringUtil.isBlank(putKeyType)) {
                putKeyType = "1";
            }
            JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
            JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
            if (config == null) {
                logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->run,未获取到配置");
                return null;
            }
            String putKey = config.getString("putKey");
            if (StringUtil.isBlank(putKey)) {
                logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->run,未获取到配置");
                return null;
            }
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            CouponGeneral couponGeneral = this.getCouponGeneral(screenItemInfo, putKey);

            JSONObject qa = this.getQA(screenItemInfo);

            List<String> iconList = Arrays.asList("https://img10.360buyimg.com/imagetools/jfs/t1/318804/17/18626/226755/68808cc7F4e874f54/107760ac8c7f9743.png", "https://img10.360buyimg.com/imagetools/jfs/t1/299607/30/22578/226935/68808ad9F975c29a5/489480b03a64bfa7.png", "https://img10.360buyimg.com/imagetools/jfs/t1/289962/37/21397/226940/68808ad9Ffcc09cf4/28c78ed72cf4f3d2.png");
            Random random = new Random();
            Map<String, Object> chatInfo = new HashMap<>();
            chatInfo.put("backGroundImage", iconList.get(random.nextInt(iconList.size())));
            chatInfo.put("bgColorImage", "https://img10.360buyimg.com/imagetools/jfs/t1/301559/24/25344/41900/68824acdF17bb5d1e/45abe26168ea7308.png");
            chatInfo.put("secondTitle", qa.get("q"));
            chatInfo.put("secondSubTitle", qa.get("a"));
            if (couponGeneral != null) {
                chatInfo.put("couponTitle", couponGeneral.getCouponTitle());
                chatInfo.put("limitStr", couponGeneral.getLimitStr());
                chatInfo.put("couponId", couponGeneral.getCouponId());
                chatInfo.put("endTime", "有效期至" + DateUtil.formatDate(couponGeneral.getEndTime(), "yyyy-MM-dd"));
                //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
                //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
                //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
                int couponStyle = couponGeneral.getCouponStyle();
                String discountDesc = null;
                if (0 == couponStyle) {
                    discountDesc = "满" + couponGeneral.getQuota().stripTrailingZeros().toPlainString() + "元可用";
                    if (couponGeneral.getDiscount() != null) {
                        chatInfo.put("discount", couponGeneral.getDiscount().stripTrailingZeros().toPlainString());
                    }
                    chatInfo.put("couponStyle", couponStyle);
                }
                if (3 == couponStyle) {
                    Map<String, String> batchExtMap = couponGeneral.getExtInfo();
                    DiscountInfo discountInfo = couponGeneral.getDiscountInfo();
                    String s = batchExtMap.get("19");
                    JSONObject jsonObject = JsonUtil.parseObject(s);
                    if (Objects.nonNull(jsonObject)) {
                        discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
                    }
                    if (discountInfo != null) {
                        DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                        if (discountItem != null) {
                            discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "元可用";
                            chatInfo.put("discount", discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString());
                        }
                    }
                    chatInfo.put("couponStyle", couponStyle);
                }
                chatInfo.put("discountDesc", discountDesc);
            }
            logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->run,chatInfo={}", JsonUtil.toJSONString(chatInfo));
            JSONObject cardObj = new JSONObject();
            cardObj.put("data", chatInfo);
            cardObj.put("position", "list");
            cardObj.put("code", "biz_couponCard");
            cardObj.put("nativeId", "00010248");
            listener.onAttachmentEvent(Collections.singletonList(cardObj));
            resultMap.put("isFinish", true);
            return resultMap;
        } catch (Exception e) {
            logger.error("RobotChatbotOpenBlindFlowNode_172BizVega#run error", e);
            resultMap.put("isFinish", true);
            resultMap.put("success", false);
        }
        return resultMap;
    }


    private CouponGeneral getCouponGeneral(ScreenItemInfo screenItemInfo, String putKey) {
        JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
        String testCouponId = testCouponIdJson.getString(screenItemInfo.getPin());
        String couponId = null;
        if (StringUtil.isBlank(testCouponId)) {
            BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
            if (couponRuleBatch == null) {
                return null;
            }
            BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
            //发失败，快速结束，不推消息。发成功，推红包卡片
            if (batchGetCouponResult == null || batchGetCouponResult.getBaseResult() == null || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
                return null;
            }
            CouponInfo couponInfo = null;
            Map<String, GetCouponResult> getCouponResults = batchGetCouponResult.getGetCouponResults();
            if (MapUtils.isNotEmpty(getCouponResults)) {
                Collection<GetCouponResult> values = getCouponResults.values();
                if (CollectionUtil.isNotEmpty(values)) {
                    for (GetCouponResult value : values) {
                        BaseResult baseResult = value.getBaseResult();
                        if (baseResult != null && 999 == baseResult.getResultCode()) {
                            List<CouponInfo> couponInfoList = value.getCouponInfoList();
                            if (CollectionUtil.isNotEmpty(couponInfoList)) {
                                couponInfo = couponInfoList.stream().findFirst().orElse(null);
                            }
                        }
                    }
                }
            }
            if (couponInfo == null) {
                return null;
            }
            couponId = couponInfo.getCouponId();
        } else {
            couponId = testCouponId;
        }
        List<CouponGeneral> couponGenerals = null;
        if (StringUtil.isNotBlank(couponId)) {
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Arrays.asList(couponId));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        }
        CouponGeneral couponGeneral = null;
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            couponGeneral = couponGenerals.stream().findFirst().orElse(null);
        }
        if (couponGeneral == null) {
            return null;
        }
        return couponGeneral;
    }


    private JSONObject getQA(ScreenItemInfo screenItemInfo) {
        Random random = new Random();
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,bizCode={}", bizCode);
        String keyword = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "keyword");
        //检索场-Query词
        if (Objects.equals(bizCode, "jdsearch") && StringUtil.isNotBlank(keyword)) {
            String keywordDecode = keyword;
            try {
                keywordDecode = URLDecoder.decode(keyword, "utf-8");
            } catch (UnsupportedEncodingException e) {
                logger.error("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,error", e);
            }
            logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,keywordDecode={}", keywordDecode);
            List<JSONObject> cardInfoByQuery = esotericaCardCacheService.getCardInfoByQuery(keywordDecode);
            logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,cardInfoByQuery={}", JsonUtil.toJSONString(cardInfoByQuery));
            if (CollectionUtil.isNotEmpty(cardInfoByQuery)) {
                return cardInfoByQuery.get(random.nextInt(cardInfoByQuery.size()));
            }
        }
        String skuId = null;
        //商详场-咨询sku所属三级类目
        if (Arrays.asList("skuDetail").contains(bizCode)) {
            skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        }
        //泛场域-最近一个浏览的营养sku所属三级类目
        if (StringUtil.isBlank(bizCode)) {
            List<BrowseHistory> browseHistoryByPin = browseHistoryApiRpc.getBrowseHistoryByPin(screenItemInfo.getPin());
            if (CollectionUtil.isNotEmpty(browseHistoryByPin)) {
                BrowseHistory browseHistory = browseHistoryByPin.get(0);
                skuId = browseHistory.getBizId();
            }
        }
        if (StringUtil.isNotBlank(skuId)) {
            List<String> skuList = new ArrayList<>();
            skuList.add(skuId);
            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
            if (MapUtils.isNotEmpty(productInfoBySkuIds)) {
                ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                if (productInfo != null) {
                    Integer catid = productInfo.getCatid();
                    logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,catid={}", catid);
                    List<JSONObject> cardInfoByCategoryId = esotericaCardCacheService.getCardInfoByCategoryId(Long.valueOf(catid));
                    logger.info("RobotChatbotOpenBlindFlowNode_172BizVega->getQA,cardInfoByCategoryId={}", JsonUtil.toJSONString(cardInfoByCategoryId));
                    if (CollectionUtil.isNotEmpty(cardInfoByCategoryId)) {
                        return cardInfoByCategoryId.get(random.nextInt(cardInfoByCategoryId.size()));
                    }
                }
            }
        }

        //获取默认数据
        List<JSONObject> defalutList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "robot_defalut_qa_list", JSONObject.class);
        return defalutList.get(random.nextInt(defalutList.size()));
    }

}
