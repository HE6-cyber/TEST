package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * 京东plus
 *
 * @author zhangyafeng1
 * @date 2024-12-13 00:05
 */
public class FrontFassGetPlusTongTianTaFloorV2Script extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetPlusTongTianTaFloorV2Script.class);
    /**
     * 25年plus权益duccKey
     */
    private static final String DUCC_KEY_YEAR25 = "plus_tongtianta_beneficial_year25_floor";

    @Value('${ducc-env}')
    private String env;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetPlusTongTianTaFloorV2Script->run,binding:{}", JsonUtil.toJSONString(binding));
        String userPin = (String) binding.getVariable("pin");
        if (StringUtil.isBlank(userPin)) {
            return new HashMap();
        }
        // 查询plus权益
        List<UserServicePackageAllFieldDTO> list = queryYear25PlusRights(userPin);
        Map map = dealBeneficial(userPin, list);
        return map;
    }

    /**
     * 判断是否包含25年以前的老包
     * 无包：0
     * 有老包：1 包括只有老包和新老包都有
     * 只有新包：2
     *
     * @param list
     * @return
     */
    private int judgeBeneficialYear(List<UserServicePackageAllFieldDTO> list) {
        if (CollectionUtil.isEmpty(list)) {
            // 既没有24年包，又没有25年包，也就是包都用完了
            return 0;
        }
        boolean haveYear24Beneficial = false;
        boolean haveYear25Beneficial = false;
        for (UserServicePackageAllFieldDTO dto : list) {
            // 8001003代表25年新包，如果有服务包version不是8001003说明是25年前的老包
            if (Objects.equals(dto.getServicePackageTypeVersion(), Integer.valueOf(8001003))) {
                // 有25年包，置为true
                haveYear25Beneficial = true;
            } else {
                // 有24年包，置为true
                haveYear24Beneficial = true;
            }
            // list中同时具有24年包和25年包，返回1，不用继续循环了
            if (haveYear24Beneficial && haveYear25Beneficial) {
                return 1;
            }
        }
        // 能执行到这里，说明list中不会同时具有24年包和25年包，那么就看只有24年包还是只有25年包
        if (haveYear24Beneficial) {
            // 只有24年包，返回1
            return 1;
        }
        if (haveYear25Beneficial) {
            // 只有25年包，返回2
            return 2;
        }
        // 既没有24年包，又没有25年包，也就是包都用完了
        return 0;
    }

    private Map dealBeneficial(String userPin, List<UserServicePackageAllFieldDTO> list) {
        String duccValueStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, DUCC_KEY_YEAR25, "{}");
        JSONObject duccValueJson = JsonUtil.parseObject(duccValueStr);
        // 判断是否包含25年老包
        int beneficialYear = judgeBeneficialYear(list);
        logger.info("FrontFassGetPlusTongTianTaFloorV2Script->dealBeneficial->userPin:{}, beneficialYear:{}, listIsNull:{}", userPin, beneficialYear, CollectionUtil.isEmpty(list));

        // rpc查询是否分可兑换
        boolean canExchange = false;
        // 顶部文案图
        if (beneficialYear == 1) {
            // 1表示有24年包
            duccValueJson.put("topTextImg", duccValueJson.getJSONObject("topTextImg").getString("oldPackageImg"));
        } else {
            // 2表示只有25年包，0表示无包，根据有没有可兑换的分区分
            // rpc查询是否分可兑换
            canExchange = canExchangePlusRights(userPin);
            if (canExchange) {
                // 有分，能执行到这里，肯定没有老包，不用再区分有没有包
                duccValueJson.put("topTextImg", duccValueJson.getJSONObject("topTextImg").getString("noOldPackageHaveScoreImg"));
            } else {
                // 无分
                if (beneficialYear == 2) {
                    // 有新包
                    duccValueJson.put("topTextImg", duccValueJson.getJSONObject("topTextImg").getString("havePackageNoScoreImg"));
                } else {
                    // 无新包
                    duccValueJson.put("topTextImg", duccValueJson.getJSONObject("topTextImg").getString("noPackageNoScoreImg"));
                }
            }
        }
        // 立即兑换按钮和兑换弹层
        if (canExchange) {
            duccValueJson.put("canExchange", true);
        } else {
            duccValueJson.put("canExchange", false);
        }

        if (CollectionUtil.isNotEmpty(list)) {
            // list已经是排过序的，取第0条即可，第0条就是推荐最近使用的服务包
            UserServicePackageAllFieldDTO rightsDto = list.get(0);
            // 总的剩余次数
            int remainingNum = 0;

            for (UserServicePackageAllFieldDTO dto : list) {
                if (!Objects.equals("virtualRight", dto.getSpecialFlag())) {
                    // 累加剩余次数，假包的次数不加
                    remainingNum += dto.getRemainingNum();
                }
            }
            duccValueJson.put("remainingNum", remainingNum);
            // 处理按钮
            dealBtn(duccValueJson, rightsDto.getStatus());
            // 处理状态戳图片
            dealStatusImg(duccValueJson, rightsDto.getStatus());
            // dealPetJumpUrl 处理宠医跳转链接，链接上要带着权益id，需要动态拼装
            dealPetJumpUrl(duccValueJson, rightsDto);
        } else {
            duccValueJson.put("remainingNum", 0);
            duccValueJson.put("totalNum", 0);
            // 处理按钮
            dealBtn(duccValueJson, 5);
            // 处理状态戳图片
            dealStatusImg(duccValueJson, 5);
        }
        // 服务包列表页
        duccValueJson.put("packageListUrl", "");
        // 出参转为map
        Map map = (Map) CovertResultUtil.getFinalResult(duccValueJson);
        return map;
    }

    /**
     * rpc查询用户25年plus服务包
     *
     * @param userPin
     * @return
     */
    private List<UserServicePackageAllFieldDTO> queryYear25PlusRights(String userPin) {
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        // 可使用
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
//        // 待生效
//        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.TO_EFFECTIVE);
//        // 已用完
//        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.USED_UP);
        param.setUserPin(userPin);
        param.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        param.setIsQueryVirtualRight(true);
        List<UserServicePackageAllFieldDTO> list = userAccountForAppRpc.queryBeneficialListWithPackage(param);
        return list;
    }

    /**
     * 是否有分可以兑换plus权益
     *
     * @param userPin
     * @return
     */
    private boolean canExchangePlusRights(String userPin) {
        try {
            Boolean can = userAccountForAppExportServiceRpc.canExchangePlusRights(userPin);
            return can;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 处理按钮
     *
     * @param duccValueJson
     * @param rightStatus   1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
     */
    private void dealBtn(JSONObject duccValueJson, Integer rightStatus) {
        // 状态，前端根据状态判断按钮是灰还是亮，已生效按钮高亮并且可点击，权益的状态：状态：1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
        boolean available = Objects.equals(rightStatus, Integer.valueOf(1)) || Objects.equals(rightStatus, Integer.valueOf(4)) || Objects.equals(rightStatus, Integer.valueOf(5));
        JSONObject lineOneJson = duccValueJson.getJSONObject("lineOne");
        JSONArray lineTwoItemArray = null;
        if (duccValueJson.containsKey("lineTwo")) {
            lineTwoItemArray = duccValueJson.getJSONArray("lineTwo");
        }
        JSONArray lineThreeItemArray = null;
        if (duccValueJson.containsKey("lineThree") && duccValueJson.getJSONObject("lineThree").containsKey("itemList")) {
            lineThreeItemArray = duccValueJson.getJSONObject("lineThree").getJSONArray("itemList");
        }
        JSONObject lineFourJson = duccValueJson.getJSONObject("lineFour");
        if (Objects.equals(rightStatus, Integer.valueOf(1))) {
            // lineOne
            lineOneJson.put("btnImg", lineOneJson.get("btnImgAvailable"));
            // 按钮可点击或不可点击状态
            lineOneJson.put("btnStatus", available);
            lineOneJson.remove("btnImgAvailable");
            lineOneJson.remove("btnImgUnavailable");
            // lineTwo
            if (Objects.nonNull(lineTwoItemArray)) {
                for (int i = 0; i < lineTwoItemArray.size(); i++) {
                    JSONObject item = lineTwoItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgAvailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineThree
            if (Objects.nonNull(lineThreeItemArray)) {
                for (int i = 0; i < lineThreeItemArray.size(); i++) {
                    JSONObject item = lineThreeItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgAvailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineFour
            lineFourJson.put("btnImg", lineFourJson.get("btnImgAvailable"));
            // 按钮可点击或不可点击状态
            lineFourJson.put("btnStatus", available);
            lineFourJson.remove("btnImgAvailable");
            lineFourJson.remove("btnImgUnavailable");
        } else if (Objects.equals(rightStatus, Integer.valueOf(4)) || Objects.equals(rightStatus, Integer.valueOf(5))) {
            // lineOne
            lineOneJson.put("btnImg", lineOneJson.get("btnImgEffectiveOrUsedUpAvailable"));
            // 按钮可点击或不可点击状态
            lineOneJson.put("btnStatus", available);
            lineOneJson.put("cardImg", lineOneJson.get("cardEffectiveOrUsedUpImg"));

            lineOneJson.remove("cardEffectiveOrUsedUpImg");
            lineOneJson.remove("btnImgAvailable");
            lineOneJson.remove("btnImgUnavailable");
            // lineTwo
            if (Objects.nonNull(lineTwoItemArray)) {
                for (int i = 0; i < lineTwoItemArray.size(); i++) {
                    JSONObject item = lineTwoItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgEffectiveOrUsedUpAvailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.put("cardImg", item.get("cardEffectiveOrUsedUpImg"));
                    item.remove("cardEffectiveOrUsedUpImg");
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineThree
            if (Objects.nonNull(lineThreeItemArray)) {
                for (int i = 0; i < lineThreeItemArray.size(); i++) {
                    JSONObject item = lineThreeItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgEffectiveOrUsedUpAvailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.put("cardImg", item.get("cardEffectiveOrUsedUpImg"));
                    item.remove("cardEffectiveOrUsedUpImg");
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineFour
            lineFourJson.put("btnImg", lineFourJson.get("btnImgEffectiveOrUsedUpAvailable"));
            // 按钮可点击或不可点击状态
            lineFourJson.put("btnStatus", available);
            lineFourJson.put("cardImg", lineFourJson.get("cardEffectiveOrUsedUpImg"));
            lineFourJson.remove("cardEffectiveOrUsedUpImg");
            lineFourJson.remove("btnImgAvailable");
            lineFourJson.remove("btnImgUnavailable");

        } else {
            // lineOne
            lineOneJson.put("btnImg", lineOneJson.get("btnImgUnavailable"));
            // 按钮可点击或不可点击状态
            lineOneJson.put("btnStatus", available);
            lineOneJson.remove("btnImgAvailable");
            lineOneJson.remove("btnImgUnavailable");
            // lineTwo
            if (Objects.nonNull(lineTwoItemArray)) {
                for (int i = 0; i < lineTwoItemArray.size(); i++) {
                    JSONObject item = lineTwoItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgUnavailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineThree
            if (Objects.nonNull(lineThreeItemArray)) {
                for (int i = 0; i < lineThreeItemArray.size(); i++) {
                    JSONObject item = lineThreeItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgUnavailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineFour
            lineFourJson.put("btnImg", lineFourJson.get("btnImgUnavailable"));
            // 按钮可点击或不可点击状态
            lineFourJson.put("btnStatus", available);
            lineFourJson.remove("btnImgAvailable");
            lineFourJson.remove("btnImgUnavailable");
        }
    }

    /**
     * 处理状态戳图片
     *
     * @param duccValueJson
     * @param rightStatus   1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
     */
    private void dealStatusImg(JSONObject duccValueJson, Integer rightStatus) {
        if (duccValueJson.containsKey("statusImg")) {
            JSONObject statusImgJson = duccValueJson.getJSONObject("statusImg");
            String key = new StringBuilder("status").append(rightStatus).append("Img").toString();
            // 根据状态从配置中取用合适状态戳图片，并将配置的key:"statusImg" 给替换掉，只需给前端返回服务包当前状态对应的图片即可
            // 无论从配置中能否取到图片，都替换掉，这样无需展示的状态就不会给前端图片了
            duccValueJson.put("statusImg", statusImgJson.getString(key));
        }
    }

    /**
     * 处理宠医跳转链接，将用户服务包id拼接到链接上
     *
     * @param duccValueJson
     * @param rightsDto
     */
    private void dealPetJumpUrl(JSONObject duccValueJson, UserServicePackageAllFieldDTO rightsDto) {
        // 宠医权益id拼接调整链接
        JSONObject lineFourJson = duccValueJson.getJSONObject("lineFour");
        String jumpUrl = lineFourJson.getString("jumpUrl");
        if (Objects.nonNull(rightsDto)) {
            jumpUrl = jumpUrl + "&servicePackageId=" + rightsDto.getRecordId();
        }
//        jumpUrl = jumpUrl.replaceAll("\\{.*?}", String.valueOf(rightsDto.getRecordId()));
        lineFourJson.put("jumpUrl", jumpUrl);
    }
}
