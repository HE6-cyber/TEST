package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.BeneficialSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.familydoctor.FamilyDoctorRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.MyServiceInitData;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import junit.framework.TestCase;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Classname AbstractMyServiceInitDataTest
 * @Description 我的服务测试类
 * @Date 2023/1/10 7:53 下午
 * @Created by xuheng
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AbstractMyServiceInitDataTest extends TestCase {
    @Mock
    private Map<String, MyServiceInitData> myServiceInitDataMap;
    @InjectMocks
    private PrivateDoctorAbstractMyServiceInitData privateDoctorAbstractMyServiceInitData;
    @InjectMocks
    private FamilyDoctorAbstractMyServiceInitData familyDoctorAbstractMyServiceInitData;
    @InjectMocks
    private UserBeneficialAbstractMyServiceInitData userBeneficialAbstractMyServiceInitData;
    @InjectMocks
    private PatientDoctorDetailInfoServiceImpl patientDoctorDetailInfoService;
    @Mock
    private JimRedisService jimRedisService;
    @Test
    public void privateDoctorAbstractMyServiceInitDatacount() {
//        PowerMockito.when(userBeneficialAbstractMyServiceInitData.beenCount(Mockito.any())).thenReturn(13);
        MyServiceParam param = new MyServiceParam();
        param.setUserPin("zxc");
        param.setPageNum(1);
        param.setPageSize(5);
        param.setStartDeviation(0);
        param.setCountMap(Maps.newHashMap());
        PowerMockito.when(jimRedisService.hGetAll(Mockito.any())).thenReturn(getresult3());
        PowerMockito.when(myServiceInitDataMap.get("privateDoctorAbstractMyServiceInitData")).thenReturn(privateDoctorAbstractMyServiceInitData);
        privateDoctorAbstractMyServiceInitData.count(param);
        System.out.println(param.getCountMap());
//        Assert.assertNotNull("content为空", param.getCountMap());
    }

    @Test
    public void test1(){
        ArrayList<Integer> objects = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            objects.add(i);
        }
        List<Integer> collect = objects.stream().skip(2).limit(10).collect(Collectors.toList());
        System.out.println(JsonUtil.toJSONString(collect));
    }

    private Map<String, String> getresult3() {
        return null;
    }

    @Mock
    private FamilyDoctorRemoteService familyDoctorRemoteService;
    @Test
    public void familyDoctorAbstractMyServiceInitDatacount() throws Exception {
        MyServiceParam param = new MyServiceParam();
        param.setUserPin("zxc");
        param.setPageNum(1);
        param.setPageSize(5);
        param.setStartDeviation(0);
        param.setCountMap(Maps.newHashMap());
        PowerMockito.when(myServiceInitDataMap.get("familyDoctorAbstractMyServiceInitData")).thenReturn(familyDoctorAbstractMyServiceInitData);
        PowerMockito.when(familyDoctorRemoteService.queryAllUserBeneficials(Mockito.any())).thenReturn(getresult());
        familyDoctorAbstractMyServiceInitData.count(param);
        System.out.println(param.getCountMap());
    }
    @Test
    public void userBeneficialAbstractMyServiceInitDatacount() {
        MyServiceParam param = new MyServiceParam();
        param.setUserPin("zxc");
        param.setPageNum(1);
        param.setPageSize(5);
        param.setStartDeviation(0);
        param.setCountMap(Maps.newHashMap());
        PowerMockito.when(myServiceInitDataMap.get("userBeneficialAbstractMyServiceInitData")).thenReturn(userBeneficialAbstractMyServiceInitData);

        PowerMockito.when(familyDoctorRemoteService.queryAllBeneficialES(Mockito.any())).thenReturn(getresult2());
        userBeneficialAbstractMyServiceInitData.count(param);
        System.out.println(param.getCountMap());
    }

    private BeneficialSummaryInfoDTO getresult2() {
        return null;
    }

    private Pagination<UserBeneficialDTO> getresult() {
        return null;
    }
}