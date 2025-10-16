package com.jd.newnethp.diag.front.center.service.patient.mq.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.VegaScriptIdConstants;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorRightsRpc;
import com.jd.newnethp.diag.front.center.service.patient.mq.DiagService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.OrderSourceEnum;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.service.RightsPackageExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2020-12-15
 */
@Service
public class DiagServiceImpl implements DiagService {
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 医患关系已删除
     */
    private final String CODE_RELATION_DEL = "200037";

    /**
     * orderServiceRpc
     */
    @Autowired
    private OrderServiceRpc orderServiceRpc;

    /**
     * 追问包次数查询
     */
    @Autowired
    private DoctorRightsRpc doctorRightsRpc;

    /**
     * Field rightsPackageExport
     */
    @Resource
    private RightsPackageExport rightsPackageExport;
    @Autowired
    private VegaService vegaService;

    @Override
    public Boolean sendGoAskPackage(Long diagId) {
        try {
            DiagDetailDTO diagDetail = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, null);
            if (diagDetail == null || diagDetail.getDiagInfoDTO() == null) {
                throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
            }
            logger.info("DiagServiceImpl-->sendGoAskPackage,diagId:{},userPin:{}", diagId,diagDetail.getDiagInfoDTO().getUserPin());
            DiagInfoDTO diagInfoDTO = diagDetail.getDiagInfoDTO();
            Object executeScript = vegaService.executeScript(VegaScriptIdConstants.AUTOSENDGOASKPACKAGE, JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(diagInfoDTO)));
            if(Objects.equals(executeScript, true)){
                return true;
            }
            return false;
        } catch (Throwable e) {
            logger.error("ReviewCenterRemoteServiceImpl-->sendRightsPackage,,cause error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR,"com.jd.newnethp.diag.review.center.export.service.RightsPackageExport.addRightsPackage error");
    }
}
