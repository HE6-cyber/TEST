package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;


import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * plus信息查询
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageDisplayPlusBeneficialInit")
public class PageDisplayPlusBeneficialInit implements PageDisplayInitData {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    @Autowired
    private UserInfoSDKService userInfoService;
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if(!AdviceConfigUtil.checkConfig(pageDisplayContext)){
            return;
        }
        String userPin = pageDisplayContext.getUserPin();

        try {
//            boolean plus = userInfoService.isPlus(userPin);
//            if(!plus){
//                return;
//            }
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.nonNull(userBeneficialDTO)){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,userBeneficialDTO);
            }
        } catch (Exception e) {
            logger.error("PageDisplayPlusBeneficialInit-->initData error",e);
        }
    }
    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validatePlusUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("PageDisplayPlusBeneficialInit--> validatePlusUserBeneficial is error", t);
        }
        return false;
    }
}
