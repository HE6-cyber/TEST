package com.jd.newnethp.diag.front.center.service.patient.index;

import com.jd.fastjson.JSON;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.RecommendDepartmentInfo;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.HomePageDepartmentDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.im.impl.ImServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.index.impl.IndexServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author songyuntong1
 * @date 2022-11-15 13:58
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class IndexServiceTest {

    @InjectMocks
    private IndexServiceImpl indexService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DoctorRecommendRpc doctorRecommendRpc;
    @Mock
    private AdvertInfoServiceRpc advertInfoServiceRpc;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;


    @Test
    public void homePageInfoDepartmentDetail() {
        Mockito.when(duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_DEPARTMENT_DETAIL_LIST, HomePageDepartmentDetailDTO.class)).thenReturn(buildHomePageDepartmentDetailDTO());
        Mockito.when(doctorRecommendRpc.getDepartmentDoctorRecommend(Mockito.any())).thenReturn(buildDepartmentDoctorRecommend());
        List<HomePageDepartmentDetailDTO> result = indexService.homePageInfoDepartmentDetail("JD账号096");
        System.err.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void homePageInfoDoctorInfoByDepId() {
        Mockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_DEPARTMENT_AND_ADVERTID, "{}")).thenReturn("{\n" +
                "  \"11\": {\n" +
                "    \"advertId\": \"06774605\",\n" +
                "    \"moreDoctorButtonJumpUrl\": \"\"\n" +
                "  },\n" +
                "  \"22\": {\n" +
                "    \"advertId\": \"06775196\",\n" +
                "    \"moreDoctorButtonJumpUrl\": \"\"\n" +
                "  },\n" +
                "  \"defaultMoreDoctorButtonJumpUrl\": \"\"\n" +
                "}");
        Mockito.when(advertInfoServiceRpc.queryMaterialAdvertById(Mockito.any())).thenReturn(buildAdvertGroupResult());
        Mockito.when(doctorSearchRpc.queryDoctorInfoByIdList(Mockito.any(),Mockito.any())).thenReturn(buildDoctorInfoClientDTOList());

        String a ="{\"pin\":\"JD账号096\",\"body\":\"{\\\"departId\\\" :11,\\\"dataType\\\" :2}\"}";
        HomePageDoctorInfoDTO result = indexService.homePageInfoDoctorInfoByDepId(JsonUtil.parseObject(a, Map.class));
        System.err.println(JsonUtil.toJSONString(result));
    }


    private List<DoctorInfoClientDTO> buildDoctorInfoClientDTOList(){
        List<DoctorInfoClientDTO> doctorInfoClientDTOList = new ArrayList<>();
        DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(111L);
        doctorInfoClientDTO.setDocName("张三");
        doctorInfoClientDTOList.add(doctorInfoClientDTO);
        return doctorInfoClientDTOList;
    }
    private AdvertGroupResult buildAdvertGroupResult(){
        AdvertGroupResult advertGroupResult = new AdvertGroupResult();
        List<AdvertResult> advertResultList = new ArrayList<>();
        AdvertResult advertResult = new AdvertResult();
        advertResult.setName("1111");
        advertResultList.add(advertResult);
        advertGroupResult.setList(advertResultList);

        return advertGroupResult;
    }

    private DepartmentDoctorRecommend buildDepartmentDoctorRecommend(){
        DepartmentDoctorRecommend departmentDoctorRecommend = new DepartmentDoctorRecommend();
        List<RecommendDepartmentInfo> departmentList = new ArrayList<>();
        RecommendDepartmentInfo recommendDepartmentInfo = new RecommendDepartmentInfo();
        recommendDepartmentInfo.setDepartId(33L);
        recommendDepartmentInfo.setDepartName("科室");
        recommendDepartmentInfo.setDiseaseDesc("科室");
        recommendDepartmentInfo.setIconUrl("科室");
        recommendDepartmentInfo.setDepartLevel(1);
        recommendDepartmentInfo.setHot(1);
        departmentList.add(recommendDepartmentInfo);
        departmentDoctorRecommend.setDepartmentList(departmentList);
        return departmentDoctorRecommend;
    }

    private List<HomePageDepartmentDetailDTO> buildHomePageDepartmentDetailDTO(){
        List<HomePageDepartmentDetailDTO> homePageDepartmentDetailDTOList = new ArrayList<>();
        HomePageDepartmentDetailDTO homePageDepartmentDetailDTO = new HomePageDepartmentDetailDTO();
        homePageDepartmentDetailDTO.setDepartLevel(1);
        homePageDepartmentDetailDTO.setDataType(1);
        homePageDepartmentDetailDTO.setDepartId(123L);
        homePageDepartmentDetailDTO.setDepartName("内科");
        homePageDepartmentDetailDTO.setHot(1);


        HomePageDepartmentDetailDTO homePageDepartmentDetailDTO2 = new HomePageDepartmentDetailDTO();
        homePageDepartmentDetailDTO2.setDepartLevel(2);
        homePageDepartmentDetailDTO2.setDataType(2);
        homePageDepartmentDetailDTO2.setDepartId(222L);
        homePageDepartmentDetailDTO2.setDepartName("外科");
        homePageDepartmentDetailDTO2.setHot(1);
        homePageDepartmentDetailDTOList.add(homePageDepartmentDetailDTO);
        homePageDepartmentDetailDTOList.add(homePageDepartmentDetailDTO2);
        return homePageDepartmentDetailDTOList;
    }


}
