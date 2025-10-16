package com.jd.newnethp.diag.front.center.service.rightspackage.impl;

import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserServicePackageParam;
import com.jd.health.management.platform.employee.export.service.UserServicePackageStandardExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.service.MemberInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/7/18 15:12:20
 */
@Service
public class RightsPackageServiceImpl implements RightsPackageService {
    /**
     * logger
     */
    private final static Logger logger = LogUtil.getLogger(RightsPackageServiceImpl.class);

    /**
     * memberInfoExport
     */
    @Resource
    private MemberInfoExport memberInfoExport;


    @Autowired
    private UserServicePackageStandardExportService userServicePackageStandardExportService;


    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center.method.RightsPackageServiceImpl.queryByPatientPinAndDiagIdAndType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MemberInfoDTO queryByPatientPinAndDiagIdAndType(MemberInfoDTO memberInfoDTO) {
        logger.info("RightsPackageServiceImpl-->queryByPatientPinAndDiagIdAndType,diagId={},memberInfoDTO={}", memberInfoDTO.getDiagId(), JsonUtil.toJSONString(memberInfoDTO));
        Result<MemberInfoDTO> result = memberInfoExport.queryByPatientPinAndDiagIdAndType(memberInfoDTO);
        logger.info("RightsPackageServiceImpl-->queryByPatientPinAndDiagIdAndType,diagId={},result={}", memberInfoDTO.getDiagId(), JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }


    /**
     * 根据用户pin+orderId 查询 用户服务包 详情信息
     * @param orderId
     * @param userPin
     * @return
     */
    @Override
    public List<UserServicePackageStandardDTO> queryStandardUserServicePackageByOrderId(Long orderId, String userPin) {

        try {
            logger.info("RightsPackageServiceImpl -> queryStandardUserServicePackageByOrderId -> 入参 userPin={}, orderId={}", userPin, orderId);

            QueryUserServicePackageParam param = new QueryUserServicePackageParam();
            param.setUserPin(userPin);
            param.setOrderId(orderId);
            JsfResult<List<UserServicePackageStandardDTO>> listJsfResult = userServicePackageStandardExportService
                    .queryStandardUserServicePackageByOrderId(param);

            logger.info(
                    "RightsPackageServiceImpl -> queryStandardUserServicePackageByOrderId -> result |  jsfResult={}",
                    JsonUtil.toJSONString(listJsfResult));

            if (listJsfResult != null && listJsfResult.isSuccess()) {
                return listJsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("RightsPackageServiceImpl -> queryStandardUserServicePackageByOrderId | error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
