package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName BuildDetailedGreetingChangeInfoTextCustomBiz
 * @Author gaoyanguo3
 * @Description 详细问诊过程中-数字人顶部文案变化
 * @Date 16:54 2025/4/22
 **/
public class BuildDetailedGreetingChangeInfoTextCustomBiz extends SingletonScript {

    private static final Map<String,String>   TEXT_FLAG_MAP = new HashMap<>();

    static {
        TEXT_FLAG_MAP.put("entry_1","我会全面了解您的情况，并仔细评估。");
        TEXT_FLAG_MAP.put("entry_over_14","患者的情况我会全面考量，请先放宽心。");
        TEXT_FLAG_MAP.put("entry_limit_14","孩子的情况我会仔细评估，请先别担心。");
        TEXT_FLAG_MAP.put("exit_1","已结合您的信息完成分析，有问题您可以继续问我。");
        TEXT_FLAG_MAP.put("exit_over_14","已结合患者的情况完成分析，您可以继续向我提问。");
        TEXT_FLAG_MAP.put("exit_limit_14","已根据孩子情况完成分析，您可以继续向我提问。");

    }



    @Override
    public Object run(Binding binding) {
        logger.info("BuildDetailedGreetingChangeInfoTextCustomBiz.run binding={}", JsonUtil.toJSONString(binding));

        if (!binding.hasVariable("dataFlag")){
            logger.error("BuildDetailedGreetingChangeInfoTextCustomBiz.run  dataFlag为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (!binding.hasVariable("patientBaseInfoDTO")){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        PatientBaseInfoDTO patientBaseInfoDTO = (PatientBaseInfoDTO) binding.getVariable("patientBaseInfoDTO");
        String dataFlag = (String) binding.getVariable("dataFlag");

        Integer relation = patientBaseInfoDTO.getRelation();


        boolean isPersonal = Objects.equals(relation,1);
        Map<String,Object> resultMap = new HashMap<>();
        // 非本人
        Integer age = null;
        if (!isPersonal){
            try {
                String birthday = patientBaseInfoDTO.getBirthday();
                if (StringUtil.isNotBlank(birthday)){
                    Date date = DateUtil.parseDate(birthday, "yyyy-MM-dd");
                    age = AgeUtil.getAge(date);
                }
            }catch (Throwable ex){
                logger.error("buildGreetingChangeInfoTextCustomBiz.birthday=ex",ex);
            }
            if (age==null){
                return null;
            }
            if (age>14){
                String  textKey = dataFlag+"_over_14";
                resultMap.put("greetingChangeInfoText",TEXT_FLAG_MAP.get(textKey));
            }else {
                String  textKey = dataFlag+"_limit_14";
                resultMap.put("greetingChangeInfoText",TEXT_FLAG_MAP.get(textKey));
            }
        }else {
            String  textKey = dataFlag+"_"+relation;
            resultMap.put("greetingChangeInfoText",TEXT_FLAG_MAP.get(textKey));
        }
        return resultMap;
    }
}
