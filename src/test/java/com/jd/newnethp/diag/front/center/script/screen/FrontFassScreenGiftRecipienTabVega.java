package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Classname FrontFassScreenGiftRecipienTabVega
 * @Description 健康送礼中心-选择送礼对象弹窗
 * @Date 2023/8/16 8:27 下午
 * @Created by zhaoshi1
 */
public class FrontFassScreenGiftRecipienTabVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private static final Map<Long, String> itemIdMap = new HashMap<>();

    private static final String defaultItemStr = "{\"title\":\"请选择您的送礼对象\",\"chooseNum\":1,\"items\":[{\"labelNameStr\":\"孩子\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/158743/1/39753/10558/65c0b3afF14ec8d3d/c8933dfb866b75b3.png\",\"labelType\":1,\"id\":7,\"labelName\":\"孩子\",\"selected\":true},{\"labelNameStr\":\"自己\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/100219/33/47349/12401/65c0b4a5Fac221a54/c7e4668aec0ae210.png\",\"labelType\":1,\"id\":8,\"labelName\":\"自己\"},{\"labelNameStr\":\"女性伴侣\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/249409/30/4314/10708/65c0b3afF1250047b/6ec18b81ff015a39.png\",\"labelType\":1,\"id\":4,\"labelName\":\"女性伴侣\"},{\"labelNameStr\":\"男性伴侣\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/107284/11/44352/10801/65c0b3afF06bade53/c12e9d6d423602ce.png\",\"labelType\":1,\"id\":3,\"labelName\":\"男性伴侣\"},{\"labelNameStr\":\"女性朋友\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/95684/32/46693/11723/65c0b3afF6184dfa6/962b24835eaa18e2.png\",\"labelType\":1,\"id\":6,\"labelName\":\"女性朋友\"},{\"labelNameStr\":\"男性朋友\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/156836/35/37501/10083/65c0b3afFffe81335/20c648f7205c9c50.png\",\"labelType\":1,\"id\":5,\"labelName\":\"男性朋友\"},{\"labelNameStr\":\"男性长辈\",\"labelImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/155757/40/40616/10122/65c0b48eF4820ca6e/2abe14cb1c1578f8.png\",\"labelType\":1,\"id\":1,\"labelName\":\"男性长辈\"},{\"labelNameStr\":\"女性长辈\",\"labelImg\":\"https://img10.360buyimg.com/imagetools/jfs/t1/240149/24/3837/10702/65c0b3afFbe92a975/634317ce6a5d18fd.png\",\"labelType\":1,\"id\":2,\"labelName\":\"女性长辈\"}],\"desc\":\"我会为您挑选营养保健好礼，快告诉我您的需求吧！\",\"bgURL\":\"https://img10.360buyimg.com/imagetools/jfs/t1/226743/38/12488/158071/65c08776F68d0ef79/324531947171f582.png\"}";
    private static final String zhongQiuItemStr = "{\"title\":\"请选择您的送礼对象\",\"chooseNum\":1,\"items\":[{\"labelNameStr\":\"男性长辈\",\"labelImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/155757/40/40616/10122/65c0b48eF4820ca6e/2abe14cb1c1578f8.png\",\"labelType\":1,\"id\":1,\"labelName\":\"男性长辈\"},{\"labelNameStr\":\"女性长辈\",\"labelImg\":\"https://img10.360buyimg.com/imagetools/jfs/t1/240149/24/3837/10702/65c0b3afFbe92a975/634317ce6a5d18fd.png\",\"labelType\":1,\"id\":2,\"labelName\":\"女性长辈\",\"selected\":true},{\"labelNameStr\":\"女性伴侣\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/249409/30/4314/10708/65c0b3afF1250047b/6ec18b81ff015a39.png\",\"labelType\":1,\"id\":4,\"labelName\":\"女性伴侣\"},{\"labelNameStr\":\"男性伴侣\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/107284/11/44352/10801/65c0b3afF06bade53/c12e9d6d423602ce.png\",\"labelType\":1,\"id\":3,\"labelName\":\"男性伴侣\"},{\"labelNameStr\":\"女性朋友\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/95684/32/46693/11723/65c0b3afF6184dfa6/962b24835eaa18e2.png\",\"labelType\":1,\"id\":6,\"labelName\":\"女性朋友\"},{\"labelNameStr\":\"男性朋友\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/156836/35/37501/10083/65c0b3afFffe81335/20c648f7205c9c50.png\",\"labelType\":1,\"id\":5,\"labelName\":\"男性朋友\"},{\"labelNameStr\":\"孩子\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/158743/1/39753/10558/65c0b3afF14ec8d3d/c8933dfb866b75b3.png\",\"labelType\":1,\"id\":7,\"labelName\":\"孩子\"},{\"labelNameStr\":\"自己\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/100219/33/47349/12401/65c0b4a5Fac221a54/c7e4668aec0ae210.png\",\"labelType\":1,\"id\":8,\"labelName\":\"自己\"}],\"desc\":\"我会为您挑选营养保健好礼，快告诉我您的需求吧！\",\"bgURL\":\"https://img10.360buyimg.com/imagetools/jfs/t1/226743/38/12488/158071/65c08776F68d0ef79/324531947171f582.png\"}";

    static {
        itemIdMap.put(144L, defaultItemStr);
        itemIdMap.put(156L, zhongQiuItemStr);
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassScreenGiftRecipienTabVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        try {
            String pin = (String) binding.getVariable("pin");
            Integer screenRecordId = (Integer) binding.getVariable("screenRecordId");
            if (StringUtils.isEmpty(pin) || screenRecordId == null) {
                logger.error("ScreenGuideShoppingVega pin or screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final String screenItemInfoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId.toString());
            final String string = jimRedisService.get(screenItemInfoCacheKey);
            final ScreenItemInfo screenItemInfo = JSON.parseObject(string, ScreenItemInfo.class);

            result.put("templateRuleStr", "请为我推荐适合{{text}}的营养礼品");
            final String itemIdMapOrDefault = itemIdMap.getOrDefault(screenItemInfo.getScreenItemId(), defaultItemStr);
            result.put("searchTabList", JSON.parseObject(itemIdMapOrDefault));
            //控制弹窗逻辑，待流式消息生成完毕后才可弹窗
            result.put("status", "1");//0，不可弹窗 1，弹窗
            result.put("msg", "正在生成中");
            String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
            result.put("customScreenBiz", customScreenBizValue);

            //送礼弹窗redis迸发锁
            boolean isLock = isTabLock(pin, screenRecordId, customScreenBizValue);
            logger.info("FrontFassScreenGiftRecipienTabVega-->inter={} isLock={}", JsonUtil.toJSONString(binding), isLock);
            if (isLock) {
                result.put("status", "0");//0，不可弹窗 1，弹窗
                result.put("msg", "正在生成中");
            }
        } catch (Exception e) {
            logger.error("FrontFassScreenGiftRecipienTabVega#run error", e);
        }
        return result;
    }

    /**
     * 转json防止jsf报错
     */
    Map jsonWriterMap(String jsonStr) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(jsonStr, Map.class);
        } catch (IOException e) {
            logger.error("FrontFassScreenGiftRecipienTabVega.jsonWriter 转json防止jsf报错", e);
        }
        return null;
    }

    /**
     * redis并发弹窗控制
     * 解锁逻辑在ScreenGuideShoppingVega，消息内传递bizValue判断解锁
     */
    private boolean isTabLock(String pin, Integer screenRecordId, String bizValue) {
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + bizValue + "_" + pin + "_" + screenRecordId;
        return jimRedisService.exsits(giftRecipienLockKey);
    }

}
