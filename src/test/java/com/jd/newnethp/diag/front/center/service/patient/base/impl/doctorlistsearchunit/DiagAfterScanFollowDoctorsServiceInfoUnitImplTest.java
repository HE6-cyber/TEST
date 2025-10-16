package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DiagAfterScanFollowDoctorsServiceInfoUnitImplTest {



    @Test
    public void testhowDiagOnlineServiceInfo() throws InvocationTargetException, IllegalAccessException {
        DiagAfterScanFollowDoctorsServiceInfoUnitImpl doctorsServiceInfoUnit = new DiagAfterScanFollowDoctorsServiceInfoUnitImpl();

        DoctorServiceInfoClientDTO serviceInfoClientDTO = new DoctorServiceInfoClientDTO();
        //关闭
        serviceInfoClientDTO.setOnSellStatus(2);
        serviceInfoClientDTO.setServiceTypeId(1);
        serviceInfoClientDTO.setBusinessTypeId(0);
        serviceInfoClientDTO.setSceneCode("basic");

        DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDoctorServiceInfoList(Lists.newArrayList(serviceInfoClientDTO));

        Method method = PowerMockito.method(DiagAfterScanFollowDoctorsServiceInfoUnitImpl.class, "showDiagOnlineServiceInfo", DoctorInfoClientDTO.class);
        boolean result = (boolean) method.invoke(doctorsServiceInfoUnit, doctorInfoClientDTO);
        Assert.assertFalse(result);

        //开启服务
        serviceInfoClientDTO.setOnSellStatus(8);

        result = (boolean) method.invoke(doctorsServiceInfoUnit, doctorInfoClientDTO);
        Assert.assertTrue(result);
    }


    @Test
    public void testhowRehabilitationGuidanceServiceInfo() throws InvocationTargetException, IllegalAccessException {
        DiagAfterScanFollowDoctorsServiceInfoUnitImpl doctorsServiceInfoUnit = new DiagAfterScanFollowDoctorsServiceInfoUnitImpl();

        DoctorServiceInfoClientDTO serviceInfoClientDTO = new DoctorServiceInfoClientDTO();
        //免费随访
        serviceInfoClientDTO.setOnSellStatus(8);
        serviceInfoClientDTO.setServiceTypeId(4);
        serviceInfoClientDTO.setBusinessTypeId(23);
        serviceInfoClientDTO.setSceneCode("commonZero");

        DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDoctorServiceInfoList(Lists.newArrayList(serviceInfoClientDTO));

        Method method = PowerMockito.method(DiagAfterScanFollowDoctorsServiceInfoUnitImpl.class, "showRehabilitationGuidanceServiceInfo", DoctorInfoClientDTO.class);
        boolean result = (boolean) method.invoke(doctorsServiceInfoUnit, doctorInfoClientDTO);
        Assert.assertFalse(result);


        DoctorServiceInfoClientDTO serviceInfoClientDTO2 = new DoctorServiceInfoClientDTO();
        //收费随访
        serviceInfoClientDTO2.setOnSellStatus(8);
        serviceInfoClientDTO2.setServiceTypeId(4);
        serviceInfoClientDTO2.setBusinessTypeId(23);
        serviceInfoClientDTO2.setSceneCode("surveyPlan01");

        doctorInfoClientDTO.getDoctorServiceInfoList().add(serviceInfoClientDTO2);

        result = (boolean) method.invoke(doctorsServiceInfoUnit, doctorInfoClientDTO);
        Assert.assertTrue(result);
    }


    @Test
    public void testShowDrugServiceInfo() throws InvocationTargetException, IllegalAccessException {

        PatientInfoDTO patientInfo = new PatientInfoDTO();
        patientInfo.setPatientId(1L);

        PatientInfoExportServiceRpc patientInfoExportServiceRpc = Mockito.mock(PatientInfoExportServiceRpc.class);
        Mockito.when(patientInfoExportServiceRpc.queryPatientInfo(Mockito.any())).thenReturn(patientInfo);


        DoctorPatientExportRpc doctorPatientExportRpc = Mockito.mock(DoctorPatientExportRpc.class);
        Mockito.when(doctorPatientExportRpc.queryDiagInfoList(Mockito.any())).thenReturn(Collections.emptyList());




        DiagAfterScanFollowDoctorsServiceInfoUnitImpl doctorsServiceInfoUnit = new DiagAfterScanFollowDoctorsServiceInfoUnitImpl();
        doctorsServiceInfoUnit.setPatientInfoExportServiceRpc(patientInfoExportServiceRpc);
        doctorsServiceInfoUnit.setDoctorPatientExportRpc(doctorPatientExportRpc);

        DoctorServiceInfoClientDTO serviceInfoClientDTO = new DoctorServiceInfoClientDTO();
        serviceInfoClientDTO.setOnSellStatus(8);
        serviceInfoClientDTO.setServiceTypeId(1);
        serviceInfoClientDTO.setBusinessTypeId(0);
        serviceInfoClientDTO.setSceneCode("applyPrescribe");

        DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDoctorServiceInfoList(Lists.newArrayList(serviceInfoClientDTO));


        DiagRelationDTO diagRelationDTO = new DiagRelationDTO();
        diagRelationDTO.setDiagType(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        diagRelationDTO.setPatientId(1L);
        diagRelationDTO.setTenantType("JD8888");


        Method method = PowerMockito.method(DiagAfterScanFollowDoctorsServiceInfoUnitImpl.class, "showDrugServiceInfo", String.class, DoctorInfoClientDTO.class, DiagRelationDTO.class);
        boolean result = (boolean) method.invoke( doctorsServiceInfoUnit, "userPin",doctorInfoClientDTO, diagRelationDTO);
        Assert.assertTrue(result);

        //服务下架,关注是否有0元开药记录,mock不存在记录
        doctorInfoClientDTO.getDoctorServiceInfoList().forEach(o -> o.setOnSellStatus(2));
        result = (boolean) method.invoke( doctorsServiceInfoUnit, "userPin",doctorInfoClientDTO, diagRelationDTO);
        Assert.assertTrue(result);



    }
}
