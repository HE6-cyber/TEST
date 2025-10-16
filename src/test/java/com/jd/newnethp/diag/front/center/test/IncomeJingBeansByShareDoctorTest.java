package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.dto.GetQrCodeImageDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.script.IncomeJingBeansByShareDoctor;
import com.jd.newnethp.diag.front.center.script.NHFEnterDiagBuildStatu;
import com.jd.newnethp.diag.front.center.script.NHFEnterDiagOpenInputBox;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctorpatient.QrCodeExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IncomeJingBeansByShareDoctorTest {

    @InjectMocks
    private IncomeJingBeansByShareDoctor incomeJingBeansByShareDoctor;

    @Mock
    private QrCodeExportRpc qrCodeExport;

    @Mock
    private JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;

    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Mock
    private DiagDetailExportRpc detailExportRpc;

    @Test
    public void incomeJingBeansByShareDoctor() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 11111L);
        param.put("pin", "JD账号");
        param.put("type", 1);

        when(detailExportRpc.getNethpDiagDetailByDiagId(Mockito.any(), Mockito.any())).thenReturn(buildDiagDetailDTO());
        when(userOperateMarkExportRpc.isRead(Mockito.any())).thenReturn(true);
        when(qrCodeExport.getQrCodeImage(Mockito.any())).thenReturn(buildGetQrCodeImageDTO());
        when(jingBeanJsfFacadeRpc.incomeBeans(Mockito.any())).thenReturn(false);
        final Binding binding = new Binding(param);
        final Object result = incomeJingBeansByShareDoctor.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }
    private GetQrCodeImageDTO buildGetQrCodeImageDTO(){
        GetQrCodeImageDTO getQrCodeImageDTO = new GetQrCodeImageDTO();
        getQrCodeImageDTO.setQrUrl("qrurl");
        return getQrCodeImageDTO;
    }
    private DiagDetailDTO buildDiagDetailDTO(){
        DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPlatformDiagId(11111L);
        diagInfoDTO.setUserPin("JD账号");
        diagDetailDTO.setDiagInfoDTO(diagInfoDTO);
        return diagDetailDTO;
    }
}
