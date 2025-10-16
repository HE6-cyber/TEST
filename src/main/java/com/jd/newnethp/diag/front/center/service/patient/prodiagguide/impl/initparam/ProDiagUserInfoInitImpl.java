package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PersonalCenterExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 获取用户数据
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagUserInfoInit")
@Deprecated
public class ProDiagUserInfoInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private PersonalCenterExportRpc personalCenterExportRpc;


    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        try{
            UserInfoDTO userInfo = personalCenterExportRpc.getUserInfo(proDiagGuideContext.getUserPin());
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_USER_INFO,userInfo);
        }catch (Exception e){
            logger.info("ProDiagUserInfoInitImpl-->initParam--error",e);
        }
    }
}
