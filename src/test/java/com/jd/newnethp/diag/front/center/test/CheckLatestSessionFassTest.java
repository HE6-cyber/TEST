package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.script.CheckLatestSessionFass;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceImpl;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/10 16:36
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, DuccUtil.class})
@PowerMockIgnore("javax.management.*")
public class CheckLatestSessionFassTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private PatientHealthFileServiceImpl patientHealthFileServiceImpl;

    @InjectMocks
    private CheckLatestSessionFass checkLatestSessionFass;

    @Test
    public void checkLatestSessionFassTest() throws IllegalAccessException {
        MemberModifier.field(CheckLatestSessionFass.class,"duccUtil").set(checkLatestSessionFass,duccUtil);
        MemberModifier.field(CheckLatestSessionFass.class,"patientHealthFileService").set(checkLatestSessionFass,patientHealthFileServiceImpl);
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);

        //模拟有会话，返回true
        PowerMockito.when(patientHealthFileServiceImpl.queryLatestSession(Mockito.any(),Mockito.any())).thenReturn(queryLatestSession());
        Map<String, Object> result = (Map<String, Object>)checkLatestSessionFass.run(createBinding());
        System.out.println("result="+result);
        Assert.assertTrue((Boolean) result.get("doctorServiceCheckResult"));

        //模拟有会话，返回false
        PowerMockito.when(patientHealthFileServiceImpl.queryLatestSession(Mockito.any(),Mockito.any())).thenReturn(queryLatestSessionNull());
        Map<String, Object> result2 = (Map<String, Object>)checkLatestSessionFass.run(createBinding());
        System.out.println("result2="+result2);
        Assert.assertFalse((Boolean) result2.get("doctorServiceCheckResult"));
    }

    private Binding createBinding() {
        Binding binding = new Binding();
        Map param = new HashMap();
        param.put("doctorDetail",buildDoctorDetailDTO());
        param.put("pin","ZSDLC");

        binding.setVariable("param", param);
        return binding;
    }

    /**
     * 模拟有会话
     * @return
     */
    public PidDpinNewDTO queryLatestSession(){
        PidDpinNewDTO pidDpinNewDTO = new PidDpinNewDTO();
        pidDpinNewDTO.setPid(0L);
        return pidDpinNewDTO;
    }

    /**
     * 模拟无会话
     * @return
     */
    public PidDpinNewDTO queryLatestSessionNull(){
        return null;
    }
    public DoctorDetailDTO buildDoctorDetailDTO(){
        DoctorDetailDTO doctorDetail = new DoctorDetailDTO();
        doctorDetail.setDoctorId(23456565343L);
        return doctorDetail;
    }
}
