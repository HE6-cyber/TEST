package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.BeneficialConvertUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname FrontFassSkinAllergyTTTScript
 * @Description 皮肤过敏通天塔接口
 * @Date 2025年03月26日18:29:17
 * @author  zhangkai317
 */
public class FrontFassSkinAllergyTTTScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassSkinAllergyTTTScript.class);


    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;


    @Value("${ducc-env}")
    private String env;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSkinAllergyTTTScript->run->binding:{}", JsonUtil.toJSONString(binding));
        Map<String,Object> result = Maps.newHashMap();

        result.put("title","过敏随心问");
        result.put("subTitleInfo",MAIN_SUBTITLE_INFO);
        result.put("textInfos",MAIN_TEXT_INFOS);
        result.put("popupWindowInfo",POPUP_WINDOW_INFO);
        result.put("backgroundImg","https://img13.360buyimg.com/imagetools/jfs/t1/278715/32/11716/65756/67e6a1e1F9bc36ccb/84107b3f82545129.png");
        Map<String,Object> btnInfo = Maps.newHashMap();
        btnInfo.put("text","立即问诊");
        if(FrontConstant.PRODUCTION_ENV.equals(env)){
            btnInfo.put("jumpUrl","https://m.healthjd.com/s/preInquiryNew?configId=1660502222509571&material=皮肤过敏&configType=7&inquiryGuideScene=116");
        }else{
            btnInfo.put("jumpUrl","https://m.healthjd.com/s/preInquiryNew?configId=1650098335915908&material=皮肤过敏&configType=7&inquiryGuideScene=116");
        }
        result.put("btnInfo",btnInfo);
        String userPin = null;
        if (binding.hasVariable("pin")){
            userPin = (String) binding.getVariable("pin");
            UserBeneficialDTO userBeneficialDTO = getUserBeneficialDTO(userPin);
            if(Objects.nonNull(userBeneficialDTO)){
                btnInfo.put("text","免费问诊（剩"+userBeneficialDTO.getResidueCount()+"次）");
            }
        }
        return result;
    }

    private UserBeneficialDTO getUserBeneficialDTO(String userPin){
        UserBeneficialDTO userBeneficialDTO = null;
        // 查询用户的权益
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        param.setUserPin(userPin);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnumList = new ArrayList<>();
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.ALLERGIES_SERVICE);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnumList);

        List<ServicePackageStatusExportEnum> servicePackageStatusExportEnums = new ArrayList<>();
        servicePackageStatusExportEnums.add(ServicePackageStatusExportEnum.EXCHANGED);
        param.setServicePackageStatusExportEnums(servicePackageStatusExportEnums);
        param.setIsQueryVirtualRight(Boolean.TRUE);
        List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS = userAccountForAppExportServiceRpc.queryUserServicePackageAllFieldDTO(param);

        if (CollectionUtils.isEmpty(userServicePackageAllFieldDTOS)) {
            return null;
        }

        for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
            if(CollectionUtils.isEmpty(userServicePackageAllFieldDTO.getRightItems())){
                continue;
            }
            List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
            for (UserRightItemAllFieldDTO rightItem : rightItems) {
                return BeneficialConvertUtil.covertUserBeneficialDTO(rightItem,userServicePackageAllFieldDTO);
            }
        }
        return null;
    }


    private static final Map<String,Object> MAIN_SUBTITLE_INFO = JsonUtil.parseObject("{\n" +
            "\t\"icon\":\"https://img12.360buyimg.com/imagetools/jfs/t1/272454/1/10232/1879/67e3ecd1F821a25d5/66ee63d9dd45235d.png\",\n" +
            "\t\"textInfos\":[\n" +
            "\t\t{\n" +
            "\t\t\t\"text\":\"治疗不满意，一直\"\n" +
            "\t\t},\n" +
            "\t\t{\n" +
            "\t\t\t\"text\":\"免费问\",\n" +
            "\t\t\t\"showWindow\":true\n" +
            "\t\t}\n" +
            "\t]\n" +
            "}",new TypeReference<Map<String,Object>>(){});
    private static final List<Map<String,Object>> MAIN_TEXT_INFOS = JsonUtil.parseObject("[\n" +
            "\t{\n" +
            "\t\t\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/271618/9/10276/1396/67e3ecbdF1d7eaf19/1cef519ec54c3bfd.png\",\n" +
            "\t\t\"textInfo\":[\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"精选皮肤过敏\"\n" +
            "\t\t\t},\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"三甲专家\",\n" +
            "\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t}\n" +
            "\t\t]\n" +
            "\t},\n" +
            "\t{\n" +
            "\t\t\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/271618/9/10276/1396/67e3ecbdF1d7eaf19/1cef519ec54c3bfd.png\",\n" +
            "\t\t\"textInfo\":[\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"30秒\",\n" +
            "\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t},\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"极速响应\"\n" +
            "\t\t\t}\n" +
            "\t\t]\n" +
            "\t},\n" +
            "\t{\n" +
            "\t\t\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/271618/9/10276/1396/67e3ecbdF1d7eaf19/1cef519ec54c3bfd.png\",\n" +
            "\t\t\"textInfo\":[\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"快至\"\n" +
            "\t\t\t},\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"28分钟\",\n" +
            "\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t},\n" +
            "\t\t\t{\n" +
            "\t\t\t\t\"text\":\"送药上门\"\n" +
            "\t\t\t}\n" +
            "\t\t]\n" +
            "\t}\n" +
            "]",new TypeReference<List<Map<String,Object>>>(){});

    private static final Map<String,Object> POPUP_WINDOW_INFO = JsonUtil.parseObject("{\n" +
            "\t\"title\":\"过敏随心问\",\n" +
            "\t\"btnInfo\":{\n" +
            "\t\t\"text\":\"我知道了\"\n" +
            "\t},\n" +
            "\t\"textInfos\":[\n" +
            "\t\t{\n" +
            "\t\t\t\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/282486/25/11263/223/67e6a438Fe1cb2dac/48c8846290d83385.png\",\n" +
            "\t\t\t\"textInfo\":[\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"如疗效不满意，将继续为您提供\"\n" +
            "\t\t\t\t},\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"免费过敏问诊服务\",\n" +
            "\t\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t\t}\n" +
            "\t\t\t]\n" +
            "\t\t},\n" +
            "\t\t{\n" +
            "\t\t\t\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/282486/25/11263/223/67e6a438Fe1cb2dac/48c8846290d83385.png\",\n" +
            "\t\t\t\"textInfo\":[\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"免费问限首次问诊用户使用，限过敏问题\"\n" +
            "\t\t\t\t}\n" +
            "\t\t\t]\n" +
            "\t\t},\n" +
            "\t\t{\n" +
            "\t\t\t\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/282486/25/11263/223/67e6a438Fe1cb2dac/48c8846290d83385.png\",\n" +
            "\t\t\t\"textInfo\":[\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"下单起一年内有效，最多免费问6次，权益过期或消耗完毕恢复9.9元正价\"\n" +
            "\t\t\t\t}\n" +
            "\t\t\t]\n" +
            "\t\t},\n" +
            "\t\t{\n" +
            "\t\t\t\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/282486/25/11263/223/67e6a438Fe1cb2dac/48c8846290d83385.png\",\n" +
            "\t\t\t\"textInfo\":[\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"首次\"\n" +
            "\t\t\t\t},\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"购药优惠5元\",\n" +
            "\t\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t\t},\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"（限皮肤过敏用药，以结算页展示为准）\"\n" +
            "\t\t\t\t}\n" +
            "\t\t\t]\n" +
            "\t\t},\n" +
            "\t\t{\n" +
            "\t\t\t\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/282486/25/11263/223/67e6a438Fe1cb2dac/48c8846290d83385.png\",\n" +
            "\t\t\t\"textInfo\":[\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"打开京东APP\"\n" +
            "\t\t\t\t},\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"搜索“过敏随心问”\",\n" +
            "\t\t\t\t\t\"isHighlight\":true\n" +
            "\t\t\t\t},\n" +
            "\t\t\t\t{\n" +
            "\t\t\t\t\t\"text\":\"，即可跳转活动页使用权益\"\n" +
            "\t\t\t\t}\n" +
            "\t\t\t]\n" +
            "\t\t}\n" +
            "\t]\n" +
            "}",new TypeReference<Map<String,Object>>(){});



}
