package com.jd.newnethp.diag.front.center.service.patient.user;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.impl.NewUserCouponInitDataServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.impl.NewUserInitDataServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.impl.PlusInitDataServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;


@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class UserTagServiceTest {

    @InjectMocks
    private PlusInitDataServiceImpl plusInitDataService;

    @InjectMocks
    private NewUserInitDataServiceImpl newUserInitDataService;

    @InjectMocks
    private NewUserCouponInitDataServiceImpl newUserCouponInitDataService;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Mock
    private OrderRightsExportRpc orderRightsExportRpc;

    @Mock
    private JimRedisService jimRedisService;

    @Mock
    private CouponInfoService couponInfoService;

    @Test
    public void plusInitData() {
        UserTagContext userTagContext = new UserTagContext();
        userTagContext.setUserPin("JD账号096");
        userTagContext.setPageId("test");
        Mockito.when(duccUtil.getObjectConfig(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(JsonUtil.parseObject("{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}"));
        Mockito.when(userAccountForAppExportServiceRpc.queryUserServicePackageAllFieldDTO(Mockito.any())).thenReturn(buildUserServicePackageAllFieldDTOList());
        UserTagVO userTagVO = plusInitDataService.initData(userTagContext);
        System.err.println(JsonUtil.toJSONString(userTagVO));
    }

    @Test
    public void newUserInitData() {
        UserTagContext userTagContext = new UserTagContext();
        userTagContext.setUserPin("JD账号096");
        userTagContext.setPageId("test");
        Mockito.when(duccUtil.getObjectConfig(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(JsonUtil.parseObject("{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}"));
        Mockito.when(orderRightsExportRpc.isNewUser(Mockito.any())).thenReturn(true);
        UserTagVO userTagVO = newUserInitDataService.initData(userTagContext);
        System.err.println(JsonUtil.toJSONString(userTagVO));
    }

    @Test
    public void newUserCouponInitData() {
        UserTagContext userTagContext = new UserTagContext();
        userTagContext.setUserPin("JD账号096");
        userTagContext.setPageId("test");
        Mockito.when(duccUtil.getObjectConfig(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(JsonUtil.parseObject("{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}"));
        Mockito.when(couponInfoService.getNewUserCouponMaxUsableTime(Mockito.any())).thenReturn(System.currentTimeMillis() + 100);
        UserTagVO userTagVO = newUserCouponInitDataService.initData(userTagContext);
        System.err.println(JsonUtil.toJSONString(userTagVO));
    }

    private List<UserServicePackageAllFieldDTO> buildUserServicePackageAllFieldDTOList(){
        List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS = new ArrayList<>();
        UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = new UserServicePackageAllFieldDTO();
        List<UserRightItemAllFieldDTO> rightItems = new ArrayList<>();
        UserRightItemAllFieldDTO userRightItemAllFieldDTO = new UserRightItemAllFieldDTO();
        userRightItemAllFieldDTO.setRemainingNum(10);
        userRightItemAllFieldDTO.setStatus(1);
        rightItems.add(userRightItemAllFieldDTO);
        userServicePackageAllFieldDTO.setRightItems(rightItems);
        userServicePackageAllFieldDTOS.add(userServicePackageAllFieldDTO);
        return userServicePackageAllFieldDTOS;
    }
}
