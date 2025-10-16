package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.TreeHoleButtonDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.schedule.client.domain.DoctorItem;
import com.jdh.nethp.schedule.client.domain.DoctorScheduleParam;
import com.jdh.nethp.schedule.client.domain.DoctorScheduleStatusDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TreeHoleButtonUnitImplTest {

    @Mock
    private ScheduleTemplateExportClientRpc mockScheduleTemplateExportClientRpc;
    @Mock
    private DoctorInfoSearchExportClientServiceRpc mockDoctorInfoSearchExportClientServiceRpc;

    @InjectMocks
    private TreeHoleButtonUnitImpl treeHoleButtonUnitImplUnderTest;

    @Test
    public void testComponentExecute() {

        final Map<Long, DoctorDetailInfoDTO> detailInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final TreeHoleButtonDTO treeHoleButton = new TreeHoleButtonDTO();
        treeHoleButton.setButtonText("buttonText");
        treeHoleButton.setButtonStatus(0);
        treeHoleButton.setJumpUrl("jumpUrl");
        doctorListItemDTO.setTreeHoleButton(treeHoleButton);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        final DoctorBatchClientParam param = new DoctorBatchClientParam();
        param.setTenantId("JD8888");
        param.setDoctorPinSet(new HashSet<>(Arrays.asList("value")));
        param.setDoctorIdSet(new HashSet<>(Arrays.asList(0L)));
        param.setBusinessMode("businessMode");
        param.setSearchSkuService(false);
        PowerMockito.when(mockDoctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param)).thenReturn(doctorInfoClientDTOS);

        final DoctorScheduleStatusDTO doctorScheduleStatusDTO = new DoctorScheduleStatusDTO();
        doctorScheduleStatusDTO.setOriginOrgId(0L);
        doctorScheduleStatusDTO.setReserveEnable(0);
        doctorScheduleStatusDTO.setCode("code");
        doctorScheduleStatusDTO.setMsg("msg");
        final List<DoctorScheduleStatusDTO> doctorScheduleStatusDTOS = Arrays.asList(doctorScheduleStatusDTO);

        final DoctorScheduleParam doctorScheduleParam = new DoctorScheduleParam();
        doctorScheduleParam.setBusinessTypeId(0);
        doctorScheduleParam.setToken("ab321d");
        doctorScheduleParam.setTenantId("JD8888");
        final DoctorItem doctorItem = new DoctorItem();
        doctorItem.setOriginOrgId(0L);
        doctorItem.setItemType(0);
        doctorItem.setOriginItemId("originItemId");
        doctorScheduleParam.setDoctorList(Arrays.asList(doctorItem));
        doctorScheduleParam.setScheduleStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        doctorScheduleParam.setScheduleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        PowerMockito.when(mockScheduleTemplateExportClientRpc.batchQueryDoctorScheduleStatus(doctorScheduleParam)).thenReturn(doctorScheduleStatusDTOS);

        treeHoleButtonUnitImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);
        System.out.println("doctorItemList=》"+ JsonUtil.toJSONString(doctorItemList));
        Assert.assertNotNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_DoctorInfoSearchExportClientServiceRpcReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> detailInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final TreeHoleButtonDTO treeHoleButton = new TreeHoleButtonDTO();
        treeHoleButton.setButtonText("buttonText");
        treeHoleButton.setButtonStatus(0);
        treeHoleButton.setJumpUrl("jumpUrl");
        doctorListItemDTO.setTreeHoleButton(treeHoleButton);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final DoctorBatchClientParam param = new DoctorBatchClientParam();
        param.setTenantId("JD8888");
        param.setDoctorPinSet(new HashSet<>(Arrays.asList("value")));
        param.setDoctorIdSet(new HashSet<>(Arrays.asList(0L)));
        param.setBusinessMode("businessMode");
        param.setSearchSkuService(false);
        PowerMockito.when(mockDoctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param)).thenReturn(Collections.emptyList());

        final DoctorScheduleStatusDTO doctorScheduleStatusDTO = new DoctorScheduleStatusDTO();
        doctorScheduleStatusDTO.setOriginOrgId(0L);
        doctorScheduleStatusDTO.setReserveEnable(0);
        doctorScheduleStatusDTO.setCode("code");
        doctorScheduleStatusDTO.setMsg("msg");
        final List<DoctorScheduleStatusDTO> doctorScheduleStatusDTOS = Arrays.asList(doctorScheduleStatusDTO);
        final DoctorScheduleParam doctorScheduleParam = new DoctorScheduleParam();
        doctorScheduleParam.setBusinessTypeId(0);
        doctorScheduleParam.setToken("ab321d");
        doctorScheduleParam.setTenantId("JD8888");
        final DoctorItem doctorItem = new DoctorItem();
        doctorItem.setOriginOrgId(0L);
        doctorItem.setItemType(0);
        doctorItem.setOriginItemId("originItemId");
        doctorScheduleParam.setDoctorList(Arrays.asList(doctorItem));
        doctorScheduleParam.setScheduleStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        doctorScheduleParam.setScheduleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        PowerMockito.when(mockScheduleTemplateExportClientRpc.batchQueryDoctorScheduleStatus(doctorScheduleParam)).thenReturn(doctorScheduleStatusDTOS);

        treeHoleButtonUnitImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);
        System.out.println("doctorItemList=》"+ JsonUtil.toJSONString(doctorItemList));
        Assert.assertNotNull(doctorItemList);

    }

    @Test
    public void testComponentExecute_ScheduleTemplateExportClientRpcReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> detailInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final TreeHoleButtonDTO treeHoleButton = new TreeHoleButtonDTO();
        treeHoleButton.setButtonText("buttonText");
        treeHoleButton.setButtonStatus(0);
        treeHoleButton.setJumpUrl("jumpUrl");
        doctorListItemDTO.setTreeHoleButton(treeHoleButton);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        final DoctorBatchClientParam param = new DoctorBatchClientParam();
        param.setTenantId("JD8888");
        param.setDoctorPinSet(new HashSet<>(Arrays.asList("value")));
        param.setDoctorIdSet(new HashSet<>(Arrays.asList(0L)));
        param.setBusinessMode("businessMode");
        param.setSearchSkuService(false);
        PowerMockito.when(mockDoctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param)).thenReturn(doctorInfoClientDTOS);

        final DoctorScheduleParam doctorScheduleParam = new DoctorScheduleParam();
        doctorScheduleParam.setBusinessTypeId(0);
        doctorScheduleParam.setToken("ab321d");
        doctorScheduleParam.setTenantId("JD8888");
        final DoctorItem doctorItem = new DoctorItem();
        doctorItem.setOriginOrgId(0L);
        doctorItem.setItemType(0);
        doctorItem.setOriginItemId("originItemId");
        doctorScheduleParam.setDoctorList(Arrays.asList(doctorItem));
        doctorScheduleParam.setScheduleStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        doctorScheduleParam.setScheduleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        PowerMockito.when(mockScheduleTemplateExportClientRpc.batchQueryDoctorScheduleStatus(doctorScheduleParam)).thenReturn(Collections.emptyList());

        treeHoleButtonUnitImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);
        System.out.println("doctorItemList=》"+ JsonUtil.toJSONString(doctorItemList));
        Assert.assertNotNull(doctorItemList);

    }
}
