package com.jd.newnethp.diag.front.center.coupon

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.b2c.base.export.domain.JsfResult
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam
import com.jd.medicine.inventory.export.service.activity.DeductionInfoExportService
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

/**
 * 不同用户发放权益优惠券
 *
 * @author wangyanwei35
 */
public class TttFloorFastDiagBeneficialScript extends SingletonScript {

    /**
     * 日志记录
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 配置服务
     */
    @Autowired
    private DuccUtil duccUtil = SpringContextHolder.getBean(DuccUtil.class);

    /**
     * 权益服务
     */
//    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc = SpringContextHolder.getBean(BeneficialJdPlusExportServiceRpc.class);

    /**
     * Rights服务
     */
    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc = SpringContextHolder.getBean(RightsInfoExportRpc.class);

    /**
     * 扣减服务
     */
    @Autowired
    private DeductionInfoExportService deductionInfoExportService = SpringContextHolder.getBean(DeductionInfoExportService.class);

    /**
     * 查询用户身份，根据不同身份返回不同的优惠券
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryCouponFloorScript->run,binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        //1、ducc获取不同身份的优惠券信息和楼层信息
        String config = getConfig();
        JSONObject configJsonObject = JsonUtil.parseObject(config);

        //2、查询用户plus权益
        String userPin = String.valueOf(binding.getVariable("pin"));
        PlusBeneficialRemainDTO plusRes = queryPlusBeneficialRemain(userPin);
        JSONObject jiSuWenZhenJsonObject = configJsonObject.getJSONObject("jiSuWenZhen");

        if (Objects.nonNull(plusRes)) {
            if (plusRes.getCount() > 0) {
                //plus文案和icon
                jiSuWenZhenJsonObject.put("bubbleIcon", jiSuWenZhenJsonObject.getString("plusBubbleIcon"));
                jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("plusBenefit")+plusRes.getCount()+"次免费");
            } else {
                //兜底普通用户文案
                jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("normalBenefit"));
            }
        } else if (isNewUser(userPin)){
            //是新人
            //查询是否能参加活动
            /*List<ActivityAttendDetailDTO>  activityInfoDetailList = getActivityAttendDetail(userPin);
            if (Objects.nonNull(activityInfoDetailList) && !activityInfoDetailList.isEmpty()) {
                //新用户文案和icon
                jiSuWenZhenJsonObject.put("bubbleIcon", jiSuWenZhenJsonObject.getString("newUserBubbleIcon"));
                jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("newUserBenefit"));
            } else {
                //兜底普通用户文案
                jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("normalBenefit"));
            }*/
            //新用户直接展示新用户文案和icon 05-22 星哥确认
            jiSuWenZhenJsonObject.put("bubbleIcon", jiSuWenZhenJsonObject.getString("newUserBubbleIcon"));
            jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("newUserBenefit"));
        } else {
            //兜底普通用户文案
            jiSuWenZhenJsonObject.put("benefit", jiSuWenZhenJsonObject.getString("normalBenefit"));
        }

        // 移除掉那些配置的文案，这些字段为了前端处理方便转化为了bubbleIcon和benefit两个字段
        jiSuWenZhenJsonObject.remove("newUserBubbleIcon");
        jiSuWenZhenJsonObject.remove("newUserBenefit");
        jiSuWenZhenJsonObject.remove("plusBubbleIcon");
        jiSuWenZhenJsonObject.remove("plusBenefit");
        jiSuWenZhenJsonObject.remove("normalBenefit");
        logger.info("QueryCouponFloorScript->run,result={}", configJsonObject.toJSONString());
        result.put("result",configJsonObject.toJSONString())
        return result;
    }

    /**
     * 配置获取
     *
     * @return
     */
    private String getConfig() {
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "TttFloorFastDiagBeneficial", """
            {
                "zhuanJiaZaiXian": {
                    "subtitle": "全国三甲专家",
                    "icon": "value",
                    "title": "专家在线",
                    "benefit": "实时在线响应",
                    "jumpUrl": "https://jd.com"
                },
                "subtitle": "京东医生7✕24小时在线答疑 365天在线 三甲专家在线接诊 ",
                "title": "24小时快速问诊服务",
                "jiSuWenZhen": {
                    "plusBubbleIcon": "value",
                    "newUserBubbleIcon": "value",
                    "subtitle": "平均30秒接诊",
                    "icon": "value",
                    "title": "极速问诊",
                    "plusBenefit": "PLUS",
                    "jumpUrl": "https://m.healthjd.com",
                    "newUserBenefit": "新人领券后9.9元",
                    "normalBenefit": "严选优质医生"
                }
            }
        """);
        logger.info("QueryCouponFloorScript script duccConfig={}", JsonUtil.toJSONString(duccConfig));
        return duccConfig;
    }

    /**
     * 权益查询
     *
     * @param userPin
     * @return
     */
    private PlusBeneficialRemainDTO queryPlusBeneficialRemain(String userPin) {
        PlusBeneficialRemainParamDTO plusParam = new PlusBeneficialRemainParamDTO();
        plusParam.setUserPin(userPin);
        plusParam.setBeneficialProvider(16);
        PlusBeneficialRemainDTO plusRes = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(plusParam);
        logger.info("QueryCouponFloorScript script plusRes={}", JsonUtil.toJSONString(plusRes));
        return plusRes;
    }

    /**
     * 新用户查询
     *
     * @param userPin
     * @return
     */
    private boolean isNewUser(String userPin) {
        return rightsInfoExportRpc.isNewUser(userPin);
    }

    /**
     * 活动查询
     * @param userPin
     * @return
     */
    private List<ActivityAttendDetailDTO> getActivityAttendDetail(String userPin) {
        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setActivityType(4); //固定值
        param.setUserPin(userPin);
        JsfResult<List<ActivityAttendDetailDTO>> result = deductionInfoExportService.getActivityAttendDetail(param, RxClientUtil.getNhpClientInfo());
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return  result.getData();
        }
        return null;
    }

}
