package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 秒问京医 猜你想问
 * 跟PageDisplayAdviceConfigByIdInit 组件的区别是：
 * PageDisplayAdviceConfigByIdInit 需要configId configType material等参数
 * PageDisplayJdDoctorAdviceConfigByIdInit 本组件不需要configId configType material等参数，因为该组件是秒问京医生等场景在预问诊流程中调用的，没有configId configType material 等参数
 * 秒问京医 中的猜你想问，没有物料
 * @Description:
 * @Author liliting1
 * @Date 2022/10/24 10:54 下午
 */
@Service("pageDisplayJdDoctorAdviceConfigByIdInit")
public class PageDisplayJdDoctorAdviceConfigByIdInit implements PageDisplayInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageDisplayJdDoctorAdviceConfigByIdInit.class);

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Integer configType = pageDisplayContext.find("configType", Integer.class);
        if(configType == null){
            configType = AdviceConfigEnumCollection.ConfigType.JD_DOCTOR.getType();//秒问京医生
        }
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        adviceParamDTO.setPin(pageDisplayContext.getUserPin());
        AdviceAssociateDTO adviceConfigDTO = adviceConfigQueryExportRpc.queryNoMaterialNoChannel(adviceParamDTO);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DTO,adviceConfigDTO);
    }
}