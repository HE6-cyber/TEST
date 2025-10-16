package com.jd.newnethp.diag.front.center.test;

import com.jd.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.health.management.platform.employee.export.service.DiagInfoExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.rpc.DiagMultipleQueryRpc;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeTransformationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBasicServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail.DoctorBenefitServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.RightItemRecordServiceRpcImpl;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorBenefitServiceImplTest {
    @InjectMocks
    private DoctorBenefitServiceImpl doctorBenefitService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Mock
    private DiagMultipleQueryRpc diagMultipleQueryRpc;
    @Mock
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;
    @Mock
    private Future<DiagInfoDTO> future;



    @Test
    public void buttonTest() throws ExecutionException, InterruptedException, TimeoutException {

        // 创建 mock 对象
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        //owerMockito.when(future.get(Mockito.any(),Mockito.any())).thenReturn(diagInfoDTO);
        DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        List<DoctorServiceInfoClientDTO> list = new ArrayList<>();
        DoctorServiceInfoClientDTO clientDTO = new DoctorServiceInfoClientDTO();
        clientDTO.setSkuId(123L);
        clientDTO.setServiceTypeId(1);
        list.add(clientDTO);
        doctorDetail.setDoctorServiceInfoClientDTO(list);
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setBenefitId(123L);
        queryDoctorDetailParam.setDoctorId(123L);
        queryDoctorDetailParam.setPin("testpin");
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setServicePackageRecordId(123L);
        userBeneficialDTO.setDiagType(10000);
        userBeneficialDTO.setBeneficialId(123L);
        userBeneficialDTO.setSkuId(123L);
        userBeneficialDTO.setDiagBusinessScene(123L);
        RightPropsRelationDTO rightPropsRelationDTO = new RightPropsRelationDTO();
        rightPropsRelationDTO.setPropId(138608536715265L);
        rightPropsRelationDTO.setPropvalueName("10000");
        userBeneficialDTO.setRightProps(new ArrayList<>(Arrays.asList(rightPropsRelationDTO)));
        Long benefitId = queryDoctorDetailParam.getBenefitId();
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(), Mockito.any())).thenReturn(userBeneficialDTO);
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(getDuccConfig());
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO  dto = new com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO();
        dto.setDiagnoseStatus(1);
        dto.setPlatformDiagId(123L);
        PowerMockito.when(diagMultipleQueryRpc.getNewDiagInfo(Mockito.any(),Mockito.any())).thenReturn(dto);
        List<EquityCategoryDoctorDTO> equityCategoryDoctorDTOS = new ArrayList<>();
        EquityCategoryDoctorDTO equityCategoryDoctorDTO = new EquityCategoryDoctorDTO();
        equityCategoryDoctorDTO.setDoctorId(123L);
        equityCategoryDoctorDTO.setSkuId(123L);
        equityCategoryDoctorDTOS.add(equityCategoryDoctorDTO);
        PowerMockito.when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(equityCategoryDoctorDTOS);
        // 执行方法
        doctorBenefitService.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);

        // 验证结果
        System.out.println(userAccountForAppExportServiceRpc.queryBeneficial(queryDoctorDetailParam.getPin(), benefitId));
        System.out.println(JsonUtil.toJSONString(doctorDetailResponse.getDoctorServiceButtonDTO()));

    }

    public String getDuccConfig(){
        String duccConfig = "{\n" +
                "  \"im\": {\n" +
                "    \"text\": \"去咨询\",\n" +
                "    \"url\": \"https://im.healthjd.com/im/?diagId=${platformDiagId}\"\n" +
                "  },\n" +
                "  \"phone\": {\n" +
                "    \"text\": \"去咨询\",\n" +
                "    \"url\": \"https://m.healthjd.com/s/phoneInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}&beneficialId=${beneficialId}\"\n" +
                "  },\n" +
                "  \"video\": {\n" +
                "    \"text\": \"去咨询\",\n" +
                "    \"url\": \"https://m.healthjd.com/s/videoInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}&beneficialId=${beneficialId}\"\n" +
                "  },\n" +
                "  \"diag\": {\n" +
                "    \"text\": \"去咨询\",\n" +
                "    \"url\": \"https://m.healthjd.com/s/preInquiry?id=${doctorId}&noClear=true&serviceTypeId=${serviceTypeId}&skuId=${skuId}&sourceId=1&businessScene=101&beneficialId=${beneficialId}&imageText=long\"\n" +
                "  }\n" +
                "}";
        return duccConfig;
    }

}
