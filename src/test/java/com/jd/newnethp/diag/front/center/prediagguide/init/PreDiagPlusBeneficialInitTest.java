package com.jd.newnethp.diag.front.center.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/28 14:44
 * @PackageName:com.jd.newnethp.diag.front.center.prediagguide.init
 * @ClassName: PreDiagPlusBeneficialInitTest
 * @Description: TODO
 * @Version 1.0
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagPlusBeneficialInitTest {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagPlusBeneficialInitTest.class);

    @Mock
    private UserInfoSDKService userInfoService;

    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Mock
    private DuccUtil duccUtil;


    @Test
    public void getPreDiagExecuteInitData() {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        // 查询plus
        try {
            boolean isPlus = userInfoService.isPlus("53861185-429254");
            if (!isPlus) {
                logger.info("PreDiagPlusBeneficialInitTest -> getPreDiagExecuteInitData, isPlus ");
            }
            List<UserBeneficialDTO> plus = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials("53861185-429254");
            if (CollectionUtil.isNotEmpty(plus)) {
                for (UserBeneficialDTO userBeneficialDTO : plus) {
                    context.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, userBeneficialDTO);
                    logger.info("PreDiagPlusBeneficialInitTest -> getPreDiagExecuteInitData, context={}", JsonUtil.toJSONString(context));
                }
            }
            /**
             * 判断是plus 但是剩余权益次数为0
             */
            Boolean isJuglePlusSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PLUS_BENEFICIAL_JUGLE_WITCH, true);
            if (isJuglePlusSwitch) {
                //是plus, 但是plus权益次数为0了
                UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
                userBeneficialDTO.setResidueCount(0);
                context.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, userBeneficialDTO);
                logger.info("PreDiagPlusBeneficialInitTest -> getPreDiagExecuteInitData, context={}", JsonUtil.toJSONString(context));
            }

        } catch (Exception e) {
            logger.info("PreDiagPlusBeneficialInit--> find plus is error", e);
        }
    }

}
