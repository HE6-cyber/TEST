package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.health.medical.examination.export.service.CheckReportForManExportService;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.util.CustomerJsonDataUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.slf4j.Logger;

/**
 * 单元测试
 *
 * @author chailin6
 * @date 2023-07-27 22:35
 */
public class DiagInfoInitTest {
    @Mock
    Logger logger;
    @Mock
    DuccUtil duccUtil;
    @Mock
    OrderServiceRpc orderServiceRpc;
    @Mock
    CheckReportForManExportService checkReportForManExportService;
    @Mock
    TenantCommon tenantCommon;
    @Mock
    ApplyReportExportServiceRpc applyReportExportServiceRpc;
    @Mock
    CustomerJsonDataUtil customerJsonDataUtil;
    @Mock
    DoctorSearchRpc doctorSearchRpc;
    @Mock
    ListDuccConfigManager listDuccConfigManager;
    @Mock
    VegaService vegaService;
    @InjectMocks
    DiagInfoInit diagInfoInit;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSetBaseDiagTypeDesc() throws Exception {
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        InnerBusinessData innerBusinessData = new InnerBusinessData();
        innerBusinessData.setBusinessScene(525);
        diagInfoTransferDTO.setInnerBusinessDataObj(innerBusinessData);
        Whitebox.invokeMethod(diagInfoInit, "setBaseDiagTypeDesc",
                diagInfoTransferDTO, false);
        System.out.println(diagInfoTransferDTO.getBaseDiagTypeDesc());
        assert "图文问诊".equals(diagInfoTransferDTO.getBaseDiagTypeDesc());
    }

}
