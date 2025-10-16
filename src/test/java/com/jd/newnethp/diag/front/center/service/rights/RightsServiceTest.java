package com.jd.newnethp.diag.front.center.service.rights;
import com.google.common.collect.Lists;
import java.util.Date;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FollowUpCouponDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.impl.RightsServiceImpl;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * 权益单元测
 *
 * @author zhaobaolin1
 * @date 2022-08-08 3:43 下午
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class RightsServiceTest {

    @InjectMocks
    private RightsServiceImpl rightsService;

    @Mock
    private DeductionInfoRpc deductionInfoRpc;

    @Test
    public void getCouponByActivityType(){
        String userPin = "TEST";
        Integer activityType = 39;
        PowerMockito.when(deductionInfoRpc.getActivityAttendDetail(Mockito.any())).thenReturn(this.bulidActivityAttendDetailDTOList());
        List<FollowUpCouponDTO> couponByActivityType = rightsService.getCouponByActivityType(userPin, activityType);
        Assert.assertNotNull(couponByActivityType);
    }


    private List<ActivityAttendDetailDTO> bulidActivityAttendDetailDTOList(){
        List<ActivityAttendDetailDTO> activityAttendDetailDTOList = new ArrayList<>();
        ActivityAttendDetailDTO activityAttendDetailDTO = new ActivityAttendDetailDTO();
        activityAttendDetailDTO.setId(0L);
        activityAttendDetailDTO.setActivityId(0L);
        activityAttendDetailDTO.setActivityAttendId(0L);
        activityAttendDetailDTO.setActivityContentType(0);
        activityAttendDetailDTO.setActivityResultType(0);
        activityAttendDetailDTO.setOriginId("");
        activityAttendDetailDTO.setResultCode("");
        activityAttendDetailDTO.setResultMsg("");
        activityAttendDetailDTO.setResultData(Lists.newArrayList());
        activityAttendDetailDTO.setCreated(new Date());
        activityAttendDetailDTOList.add(activityAttendDetailDTO);
        return activityAttendDetailDTOList;
    }
}
