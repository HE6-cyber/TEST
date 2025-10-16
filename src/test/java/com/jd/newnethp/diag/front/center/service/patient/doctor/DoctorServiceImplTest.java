package com.jd.newnethp.diag.front.center.service.patient.doctor;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.DoctorService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import org.apache.commons.collections.MapUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author zhangqi1011
 * @Date 2023/1/10 22:59
 * @PackageName: com.jd.newnethp.diag.front.center.service.patient.doctor
 * @ClassName: DoctorServiceImplTest
 * @Description: TODO
 * @Version 1.0
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DoctorServiceImplTest {


    /**
     * doctorBaseInfoService
     */
    @Mock
    private DoctorBaseInfoService doctorBaseInfoService;


    @Test
    public void homePageInfoDoctorInfoByDepId() {
        SubmitOrderCardContext submitOrderCardContext = new SubmitOrderCardContext();
        Map<String,Object> contextParam = new HashMap<>();
        contextParam.put("doctorId", 355213151602L);
        submitOrderCardContext.setContextParam(contextParam);
        submitOrderCardContext.setUserPin("hyxinren175");
        Long doctorId = getDoctorId(submitOrderCardContext);
        if (Objects.isNull(doctorId)) {
            return;
        }
        String userPin = submitOrderCardContext.getUserPin();
        if (StringUtil.isBlank(userPin)) {
            System.out.println("getDoctorId, userPin 为空 = " + userPin);
            return;
        }
        Boolean isShowFastService = doctorBaseInfoService.checkDoctorShowFastService(doctorId, userPin);
        DoctorService doctorService = new DoctorService();
        doctorService.setShowConvenientService(isShowFastService);
        submitOrderCardContext.setDoctorService(doctorService);
        System.out.println("ctorFastServiceImpl -> buildCardInfo, contextParam=" + JSON.toJSONString(submitOrderCardContext));
    }

    private Long getDoctorId(SubmitOrderCardContext submitOrderCardContext) {
        Map<String, Object> param = submitOrderCardContext.getContextParam();
        if (MapUtils.isEmpty(param)) {
            System.out.println("orServiceImpl -> getDoctorId, param 为空  param = " + param);
            return null;
        }
        Object doctorIdObject = param.get(SubmitOrderCardConstant.DOCTOR_ID);
        if (Objects.isNull(doctorIdObject)) {
            System.out.println("orServiceImpl -> doctorIdObject, param 为空  param = " + doctorIdObject);
            return null;
        }
        return (Long) doctorIdObject;
    }


}
