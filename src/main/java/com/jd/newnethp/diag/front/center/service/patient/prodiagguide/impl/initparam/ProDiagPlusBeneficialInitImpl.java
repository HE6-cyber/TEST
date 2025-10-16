package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * plus权益
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagPlusBeneficialInit")
public class ProDiagPlusBeneficialInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private UserInfoSDKService userInfoService;

    @Resource
    private DuccUtil duccUtil;

   @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        if(StringUtil.isBlank(proDiagGuideContext.getUserPin())){
            return;
        }
        // 查询plus
        try{
//            boolean isPlus = userInfoService.isPlus(proDiagGuideContext.getUserPin());
//            if(!isPlus){
//                return;
//            }
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(proDiagGuideContext.getUserPin());
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.isNull(userBeneficialDTO)){
                return;
            }
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,userBeneficialDTO);
            proDiagGuideContext.put(PreDiagGuideConstant.IS_PLUS,Boolean.TRUE);
//            /**
//             * 判断是plus 但是剩余权益次数为0
//             */
//            Boolean isJuglePlusSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PLUS_BENEFICIAL_JUGLE_WITCH,true);
//            if (isJuglePlusSwitch){
//                //是plus, 但是plus权益次数为0了
//                UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
//                userBeneficialDTO.setResidueCount(0);
//                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,userBeneficialDTO);
//            }

        }catch (Exception e){
            logger.info("ProDiagNewUserBeneficialInitImpl--> find plus is error",e);
        }


    }
}
