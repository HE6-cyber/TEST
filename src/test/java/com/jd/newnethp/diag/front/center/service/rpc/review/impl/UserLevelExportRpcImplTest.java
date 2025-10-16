package com.jd.newnethp.diag.front.center.service.rpc.review.impl;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionMethodCloseService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserLevelExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;
import com.jd.newnethp.diag.review.center.export.service.UserLevelExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtil.class, JsonUtil.class, ClientUtil.class, BusinessException.class})
public class UserLevelExportRpcImplTest {
    @Mock
    private UserLevelExport userLevelExport;
    @Mock
    private ExceptionMethodCloseService exceptionMethodCloseService;
    @InjectMocks
    private UserLevelExportRpcImpl userLevelExportRpcImpl;
    @Mock
    private Logger logger;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtil.class);
        PowerMockito.mockStatic(JsonUtil.class);
        PowerMockito.mockStatic(ClientUtil.class);
        PowerMockito.mockStatic(BusinessException.class);
        when(LogUtil.getLogger(any(Class.class))).thenReturn(logger);
    }
    @Test
    public void testGetUserLevel_Success() throws Exception {
        // Mock the dependencies
        UserLevelDTO userLevelDTO = new UserLevelDTO();
        userLevelDTO.setUserPin("userPin");
        userLevelDTO.setLevel("level");
        JsfResult<UserLevelDTO> userLevelResult = new JsfResult<>();
        userLevelResult.setCode(BusinessErrorCode.SUCCESS.getCode());
        userLevelResult.setData(userLevelDTO);
        when(userLevelExport.getUserLevel(any(), any())).thenReturn(userLevelResult);
        // Invoke the method under test
        UserLevelDTO result = userLevelExportRpcImpl.getUserLevel("userPin", "level");
        // Verify the result
        Assert.assertEquals(userLevelDTO, result);
    }
    @Test(expected = BusinessException.class)
    public void testGetUserLevel_Exception() throws Exception {
        // Mock the dependencies
        when(userLevelExport.getUserLevel(any(), any())).thenThrow(new Exception());
        // Invoke the method under test
        userLevelExportRpcImpl.getUserLevel("userPin", "level");
        // The expected BusinessException should be thrown
    }
}