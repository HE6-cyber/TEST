package com.jd.newnethp.diag.front.center.script.coupon;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.service.activity.DeductionInfoExportService;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 不同用户发放权益优惠券
 *
 * @author wangyanwei35
 */
public class QueryCouponFloorScriptJava extends SingletonScript {

    /**
     * 日志记录
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 配置服务
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 权益服务
     */
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    /**
     * Rights服务
     */
    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;

    /**
     * 扣减服务
     */
    @Autowired
    private DeductionInfoExportService deductionInfoExportService;

    /**
     * 查询用户身份，根据不同身份返回不同的优惠券
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryCouponFloorScript script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        //1、ducc获取不同身份的优惠券信息和楼层信息
        String config = getConfig();

        String content = "";
        String iconImg = "";
        //2、查询用户plus权益
        String userPin = String.valueOf(binding.getVariable("pin"));
        PlusBeneficialRemainDTO plusRes = queryPlusBeneficialRemain(userPin);
        if (Objects.nonNull(plusRes)) {
            if (plusRes.getCount() > 0) {
                //plus文案和icon
                content = String.format(getJsonElementValue(config, "plusUser", "content"), plusRes.getCount());
                iconImg = getJsonElementValue(config, "plusUser", "iconImg");
            } else {
                //兜底普通用户文案
                content = getJsonElementValue(config, "normalUser", "content");
            }
        } else {
            //3、查询用户是否是新人
            Boolean newUser = isNewUser(userPin);
            if (newUser) {
                //查询是否能参加活动
                List<ActivityAttendDetailDTO>  activityInfoDetailList = getActivityAttendDetail(userPin);
                if (Objects.nonNull(activityInfoDetailList) && !activityInfoDetailList.isEmpty()) {
                    //新用户文案和icon
                    content = getJsonElementValue(config, "newUser", "content");
                    iconImg = getJsonElementValue(config, "newUser", "iconImg");
                } else {
                    //兜底普通用户文案
                    content = getJsonElementValue(config, "normalUser", "content");
                }
            } else {
                //普通用户文案
                content = getJsonElementValue(config, "normalUser", "content");
            }
        }
        //极速问诊文案调整
        String fastDiagContent = getJsonElementValue(config, "fastDiag", "content") + content;
        String resultJsonContentReplace = replaceJsonElementValue(config, "fastDiag", "content", fastDiagContent);
        //图标ICON替换
        String resultConfig = "";
        if (StringUtils.isNoneBlank(iconImg)) {
            resultConfig = replaceJsonElementValue(resultJsonContentReplace, "fastDiag", "iconImg", iconImg);
        } else {
            resultConfig = resultJsonContentReplace;
        }
        //响应结果
        result.put("result", deleteJsonElement(resultConfig, "fastDiag", "userRole"));
        logger.info("QueryCouponFloorScript script->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * @param json
     * @param element
     * @param subElement
     * @return
     */
    public String getJsonElementValue(String json, String element, String subElement) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(json);
            JsonNode node = rootNode.findValue(element);
            return node.get(subElement).asText();
        } catch (IOException e) {
            logger.error("QueryCouponFloorScript->getJsonElementValue->error", e);
            return null;
        }
    }

    /**
     * @param json
     * @param element
     * @param subElement
     * @return
     */
    public String deleteJsonElement(String json, String element, String subElement) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(json);
            JsonNode node = rootNode.findValue(element);
            if (node != null) {
                ((ObjectNode) node).remove(subElement);
            }
            return mapper.writeValueAsString(rootNode);
        } catch (IOException e) {
            logger.error("QueryCouponFloorScript->deleteJsonElement->error", e);
            return null;
        }
    }

    /**
     * @param json
     * @param element
     * @param subElement
     * @param newContentValue
     * @return
     */
    public String replaceJsonElementValue(String json, String element, String subElement, String newContentValue) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(json);
            JsonNode node = rootNode.findValue(element);
            ((ObjectNode) node).put(subElement, newContentValue);
            return mapper.writeValueAsString(rootNode);
        } catch (IOException e) {
            logger.error("QueryCouponFloorScript->replaceJsonElementValue->error", e);
            return null;
        }
    }

    /**
     * 配置获取
     *
     * @return
     */
    private String getConfig() {
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "TttFloorFastDiagBeneficial", "{\n" +
                "    \"title\":\"24小时快速问诊服务\",\n" +
                "    \"subTitle\":\"京东医生7×24小时在线答疑  365天在线  三甲专家在线接诊\",\n" +
                "    \"items\":{\n" +
                "        \"fastDiag\":{\n" +
                "            \"title\":\"极速问诊\",\n" +
                "            \"content\":\"平均30秒接诊<br/>\",\n" +
                "            \"btnMsg\":\"立即咨询\",\n" +
                "            \"jumpUrl\":\"\",\n" +
                "            \"backgroudImg\":\"\",\n" +
                "            \"iconImg\":\"\",\n" +
                "            \"userRole\":{\n" +
                "                \"plusUser\":{\n" +
                "                    \"content\":\"PLUS%s次免费\",\n" +
                "                    \"iconImg\":\"plusIcon\"\n" +
                "                },\n" +
                "                \"newUser\":{\n" +
                "                    \"content\":\"新人领券后9.9元\",\n" +
                "                    \"iconImg\":\"newUserIcon\"\n" +
                "                },\n" +
                "                \"normalUser\":{\n" +
                "                    \"content\":\"严选优质医生\"\n" +
                "                }\n" +
                "            }\n" +
                "        },\n" +
                "        \"expertOnline\":{\n" +
                "            \"title\":\"专家在线\",\n" +
                "            \"content\":\"全国三甲专家<br/>实时在线响应\",\n" +
                "            \"btnMsg\":\"立即咨询\",\n" +
                "            \"jumpUrl\":\"\",\n" +
                "            \"backgroudImg\":\"\"\n" +
                "        }\n" +
                "    }\n" +
                "}");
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
