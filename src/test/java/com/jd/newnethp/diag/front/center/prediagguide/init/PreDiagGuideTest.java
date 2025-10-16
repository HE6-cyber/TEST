package com.jd.newnethp.diag.front.center.prediagguide.init;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/15 15:12
 * @PackageName:com.jd.newnethp.diag.front.center.prediagguide
 * @ClassName: PreDiagGuide
 * @Description: TODO
 * @Version 1.0
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagGuideTest {

    @Mock
    private PatientHealthRecordRpc patientHealthRecordRpc;


    @Test
    public void preDiagPatientInfoList(){
        ConcurrentMap<String,Object> preDiagGuideAbilityMap = Maps.newConcurrentMap();
        List<PatientInfoListItemDTO> patientInfo = getPatientList("53861185-429254");
        preDiagGuideAbilityMap.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, CollectionUtil.isNotEmpty(patientInfo));
        preDiagGuideAbilityMap.put(PreDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST,patientInfo);
        System.out.println(JSON.toJSONString(preDiagGuideAbilityMap));
    }

    @Test
    public void checkRuleEl(){
        SubmitOrderCardContext submitOrderCardContext = new SubmitOrderCardContext();
        Map<String,Object> contextParam = new HashMap<>();
        contextParam.put("payType", 0);
        contextParam.put("experimentalScheme", 4);
        submitOrderCardContext.setContextParam(contextParam);
        String string = JsonUtil.toJSONStringWithDateFormat(submitOrderCardContext);
        String el = "contextParam.payType == 0 && contextParam.experimentalScheme == 4";
        Boolean execute = (Boolean) AviatorEvaluator.execute(el, JsonUtil.parseObject(string), true);
        System.out.println("execute = " + execute);
        String el2 = "compareString('${contextParam.payType}', '1') && compareString('${contextParam.experimentalScheme}', '4')";
        Boolean result = ParseParamterUtil.elExpressHandle(el2, string);
        System.out.println("result = " + result);
    }

    /**
     * 获取患者档案
     * @param userPin 患者pin
     * @return List<PatientInfoListItemDTO> 患者档案信息
     */
    private List<PatientInfoListItemDTO> getPatientList(String userPin) {
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = new ArrayList<>();
        if (!CollectionUtil.isEmpty(intHosPatientInfoDTOS)) {
            for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                patientInfoListItemDTOList.add(buildPatientInfoListItemDTO(intHosPatientInfoDTO));
            }
        }
        return patientInfoListItemDTOList;
    }

    /**
     * 通过 IntHosPatientInfoDTO 对象构造 PatientInfoListItemDTO 对象 收敛返回字段
     *
     * @param intHosPatientInfoDTO 患者档案信息
     * @return PatientInfoListItemDTO
     */
    private PatientInfoListItemDTO buildPatientInfoListItemDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        PatientInfoListItemDTO patientInfoListItemDTO = new PatientInfoListItemDTO();
        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoListItemDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoListItemDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoListItemDTO.setPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        if (intHosPatientInfoDTO.getBirthday() != null){
            Date date = DateUtil.parseDateWithPatterns(intHosPatientInfoDTO.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE);
            patientInfoListItemDTO.setBirthday(DateUtil.formatDate(date,"yyyy-MM-dd HH:mm:ss"));
        }
        return patientInfoListItemDTO;
    }



}
