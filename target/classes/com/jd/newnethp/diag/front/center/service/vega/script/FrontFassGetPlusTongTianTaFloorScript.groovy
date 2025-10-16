package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat

/**
 * 京东plus免费问诊落地页权益楼层配置
 * 文档： https://joyspace.jd.com/pages/BIZCH5Uczt3KGudw6GPy
 * @author zhangyafeng1
 * @date 2023-11-30 23:07
 */
class FrontFassGetPlusTongTianTaFloorScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetPlusTongTianTaFloorScript.class);
    /**
     * duccKey
     */
    private static final String DUCC_KEY = "plus_tongtianta_beneficial_floor";

    @Value('${ducc-env}')
    private String env;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetPlusTongTianTaFloorScript->run,binding:{}", JsonUtil.toJSONString(binding));
        String userPin = binding.getVariable("pin") as String;
        if (StringUtil.isBlank(userPin)) {
            return new HashMap();
        }
        // 获取ducc配置
        String duccValueStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, DUCC_KEY, "{}");
        JSONObject duccValueJson = JsonUtil.parseObject(duccValueStr);
        // rpc查询用户plus服务包
        UserServicePackageAllFieldDTO rightsDto = queryPlusRights(userPin);
        if (Objects.isNull(rightsDto)) {
            return new HashMap();
        }
        // 用户服务包id
        duccValueJson.put("servicePackageRecordId", rightsDto.getRightItems().get(0).getServicePackageRecordId());
        // 服务包剩余次数
        duccValueJson.put("remainingNum", rightsDto.getRemainingNum());
        duccValueJson.put("remainingNum", rightsDto.getRightItems().get(0).getRemainingNum());
        // 服务包总次数
        duccValueJson.put("totalNum", rightsDto.getTotalNum());
        duccValueJson.put("totalNum", rightsDto.getRightItems().get(0).getTotalNum());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.M.d");
        // 服务包效期开始时间
        duccValueJson.put("rightBegin", sdf.format(rightsDto.getServiceBegin()));
        if (Objects.equals(FrontConstant.PRODUCTION_ENV, env)) {
            // 服务包详情页地址
            duccValueJson.put("rightDetailJumpUrl", "https://myhealth.jd.com/jkgl/list?source=130661545934858&businessChannel=10&dateset=131667065831593");
            // 使用记录页地址
            duccValueJson.put("rightUseRecordJumpUrl", "https://myhealth.jd.com/jkgl/detail?dateset=132163809837113&servicePackageRecordId=" + rightsDto.getRecordId());
        } else {
            // 服务包详情页地址
            duccValueJson.put("rightDetailJumpUrl", "https://myhealth.jd.com/jkgl/list?source=130661545934858&businessChannel=10&dateset=148430494105809");
            // 使用记录页地址
            duccValueJson.put("rightUseRecordJumpUrl", "https://myhealth.jd.com/jkgl/detail?dateset=132163751641089&servicePackageRecordId=" + rightsDto.getRecordId());
        }
        // 服务包状态
        duccValueJson.put("rightStatus", rightsDto.getStatus());
        // 状态，前端根据状态判断按钮是灰还是亮，待生效和已生效按钮高亮并且可点击，权益的状态：状态：1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
        boolean available = Objects.equals(rightsDto.getStatus(), Integer.valueOf(1)) || Objects.equals(rightsDto.getStatus(), Integer.valueOf(4));
        // 处理按钮
        dealBtn(duccValueJson, rightsDto.getStatus());
        // 处理状态戳图片
        dealStatusImg(duccValueJson, rightsDto.getStatus());
        // dealPetJumpUrl 处理宠医跳转链接，链接上要带着权益id，需要动态拼装
        dealPetJumpUrl(duccValueJson, rightsDto);
        // 出参转为map
        Map map = (Map) CovertResultUtil.getFinalResult(duccValueJson);

        return map
    }

    /**
     * rpc查询用户plus服务包
     * @param userPin
     * @return
     */
    private UserServicePackageAllFieldDTO queryPlusRights(String userPin) {
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();

        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        // 可使用
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        // 待生效
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.TO_EFFECTIVE);
        // 已用完
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.USED_UP);
        param.setUserPin(userPin);
        param.setIsQueryVirtualRight(Boolean.TRUE)
        param.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        List<UserServicePackageAllFieldDTO> list =  userAccountForAppRpc.queryBeneficialListWithPackage(param);
        if (CollectionUtil.isNotEmpty(list)) {
            // 权益那边有排序，这里取0号元素即可
            return list.get(0);
        } else {
            return null;
        }
    }
    /**
     * 处理按钮
     * @param duccValueJson
     * @param rightStatus 1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
     */
    private void dealBtn(JSONObject duccValueJson, Integer rightStatus) {
        // 状态，前端根据状态判断按钮是灰还是亮，已生效按钮高亮并且可点击，权益的状态：状态：1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
        boolean available = Objects.equals(rightStatus, Integer.valueOf(1)) || Objects.equals(rightStatus, Integer.valueOf(4))|| Objects.equals(rightStatus, Integer.valueOf(5));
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
        }else if(Objects.equals(rightStatus, Integer.valueOf(4))|| Objects.equals(rightStatus, Integer.valueOf(5))){
            // lineOne
            lineOneJson.put("btnImg", lineOneJson.get("btnImgEffectiveOrUsedUpAvailable"));
            // 按钮可点击或不可点击状态
            lineOneJson.put("btnStatus", available);
            lineOneJson.put("cardImg",lineOneJson.get("cardEffectiveOrUsedUpImg"))

            lineOneJson.remove("cardEffectiveOrUsedUpImg")
            lineOneJson.remove("btnImgAvailable");
            lineOneJson.remove("btnImgUnavailable");
            // lineTwo
            if (Objects.nonNull(lineTwoItemArray)) {
                for (int i = 0; i < lineTwoItemArray.size(); i++) {
                    JSONObject item = lineTwoItemArray.getJSONObject(i);
                    item.put("btnImg", item.get("btnImgEffectiveOrUsedUpAvailable"));
                    // 按钮可点击或不可点击状态
                    item.put("btnStatus", available);
                    item.put("cardImg",item.get("cardEffectiveOrUsedUpImg"))
                    item.remove("cardEffectiveOrUsedUpImg")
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
                    item.put("cardImg",item.get("cardEffectiveOrUsedUpImg"))
                    item.remove("cardEffectiveOrUsedUpImg")
                    item.remove("btnImgAvailable");
                    item.remove("btnImgUnavailable");
                }
            }
            // lineFour
            lineFourJson.put("btnImg", lineFourJson.get("btnImgEffectiveOrUsedUpAvailable"));
            // 按钮可点击或不可点击状态
            lineFourJson.put("btnStatus", available);
            lineFourJson.put("cardImg",lineFourJson.get("cardEffectiveOrUsedUpImg"))
            lineFourJson.remove("cardEffectiveOrUsedUpImg")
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
     * @param duccValueJson
     * @param rightStatus 1:已生效；2:已过期；3:已作废；4:待生效；5:已用完；6:已作废(弃用)；其中6已废弃，20231212咨询过李晨，24年plus服务包不会有这个状态值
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
     * @param duccValueJson
     * @param rightsDto
     */
    private void dealPetJumpUrl(JSONObject duccValueJson, UserServicePackageAllFieldDTO rightsDto) {
        // 宠医权益id拼接调整链接
        JSONObject lineFourJson = duccValueJson.getJSONObject("lineFour");
        String jumpUrl = lineFourJson.getString("jumpUrl");
        jumpUrl = jumpUrl.replaceAll("\\{.*?}", String.valueOf(rightsDto.getRecordId()));;
        lineFourJson.put("jumpUrl", jumpUrl);
    }
}
