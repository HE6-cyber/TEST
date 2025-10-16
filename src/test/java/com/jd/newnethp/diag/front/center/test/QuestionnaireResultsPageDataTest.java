package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.script.QuestionnaireResultsPageData;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class QuestionnaireResultsPageDataTest {

    @InjectMocks
    private QuestionnaireResultsPageData questionnaireResultsPageData;

    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Mock
    private JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;
    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Test
    public void questionnaireResultsPageDataTest() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 11111L);
        param.put("pin", "JD账号");
        param.put("type", 1);

        when(diagDetailInfoRpc.queryDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(buildDiagDetailDTO());
        when(userOperateMarkExportRpc.operateDetail(Mockito.any())).thenReturn(buildUserOperateMarkDTO());
        when(diagDetailInfoRpc.queryDiagDetailListByParentDiagId(Mockito.any())).thenReturn(buildDiagDetailDTOList());
        when(jingBeanJsfFacadeRpc.incomeBeans(Mockito.any())).thenReturn(false);
        final Binding binding = new Binding(param);
        final Object result = questionnaireResultsPageData.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

    private DiagInfoDTO buildDiagDetailDTO(){
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPlatformDiagId(11111L);
        diagInfoDTO.setUserPin("JD账号");
        return diagInfoDTO;
    }

    private List<DiagInfoDTO> buildDiagDetailDTOList(){
        List<DiagInfoDTO> diagInfoDTOS = new ArrayList<>();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPlatformDiagId(11111L);
        diagInfoDTO.setUserPin("JD账号");
        diagInfoDTOS.add(diagInfoDTO);
        return diagInfoDTOS;
    }

    private UserOperateMarkDTO buildUserOperateMarkDTO(){
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setModified(new Date());
        userOperateMarkDTO.setPin("JD账号");
        return userOperateMarkDTO;
    }
}
