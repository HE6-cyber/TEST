package com.jd.newnethp.diag.front.center.service.patient.activity.rpc.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.*;
import com.jd.medicine.inventory.export.param.*;
import com.jd.medicine.inventory.export.service.activity.DeductionInfoExportService;
import com.jd.medicine.inventory.export.service.activity.man.ActivityManageExportService;
import com.jd.medicine.inventory.export.service.ext.DeductionInfoExtService;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 获取医生参与活动rpc服务
 *
 * @author dupenglun
 * @date 2020-11-12 17:10
 */
@Service
public class DeductionInfoRpcImpl implements DeductionInfoRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 医生活动rpc
     */
    @Autowired
    private DeductionInfoExportService deductionInfoExportService;
    @Autowired
    private DeductionInfoExtService deductionInfoExtService;
    @Autowired
    private ActivityManageExportService activityManageExportService;

    /**
     * 批量获取医生活动信息
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getDoctorActivityInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ActivitySkuInfoDTO> getDoctorActivityInfoList(DoctorActivityInfoParam param) {
        logger.info("DeductionInfoRpcImpl-->getDoctorActivityInfoList rpc inspectionQueryParam={}", JsonUtil.toJSONString(param));
        List<ActivitySkuInfoDTO> activitySkuInfos = new ArrayList<>();
        try {
            JsfResult<List<ActivitySkuInfoDTO>> result = deductionInfoExportService.getDoctorActivityInfoList(param);
            logger.info("DeductionInfoRpcImpl-->getDoctorActivityInfoList rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                activitySkuInfos = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getDoctorActivityInfoList rpc,error", e);
        }
        return activitySkuInfos;
    }

    /**
     * 查询医带患活动
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getCouponActivity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponActivityInfoDTO getCouponActivity(CouponActivityParam param) {
        logger.info("DeductionInfoRpcImpl-->getCouponActivity rpc param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<CouponActivityInfoDTO> result = deductionInfoExportService.getCouponActivity(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getCouponActivity rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getCouponActivity rpc,error", e);
        }
        return null;
    }

    /**
     * 查询活动
     * @param activityQueryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getActivityByType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ActivityInfoDTO> getActivityByType(ActivityQueryParam activityQueryParam) {
        logger.info("DeductionInfoRpcImpl-->getActivityByType rpc activityQueryParam={}", JsonUtil.toJSONString(activityQueryParam));
        List<ActivityInfoDTO> activityInfos = new ArrayList<>();
        // 增加按活动类型统计
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpCustomKeyConstant.RPC_GET_ACTIVITY_BY_TYPE_UMP_PREFIX+activityQueryParam.getActivityType());
        try {
            JsfResult<List<ActivityInfoDTO>> result = deductionInfoExportService.getActivityByType(activityQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getActivityByType rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                activityInfos = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getActivityByType rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.getActivityByType exception");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return activityInfos;
    }

    /**
    * 根据活动ID查询虚拟活动详情。
    * @param couponActivityParam 活动ID
    * @return 虚拟活动详情DTO列表
    */
    @Override
    public FictitiousActivityDTO queryActivityDetailByActivityId(com.jd.newnethp.diag.front.center.export.dto.param.CouponActivityParam couponActivityParam) {
        logger.info("DeductionInfoRpcImpl-->queryActivityDetailByActivityId rpc couponActivityParam={}", JSONObject.toJSONString(couponActivityParam));
        FictitiousActivityDTO fictitiousActivityDTO = new FictitiousActivityDTO();
        try {
            DeductionActivityDTO deductionActivityDTO = new DeductionActivityDTO();
            deductionActivityDTO.setActivityId(couponActivityParam.getActivityId());
            deductionActivityDTO.setDoctorId(couponActivityParam.getDoctorId());
            JsfResult<FictitiousActivityDTO> result = activityManageExportService.queryActivityDetailByActivityId(deductionActivityDTO);
            logger.info("DeductionInfoRpcImpl-->queryActivityDetailByActivityId rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                fictitiousActivityDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->queryActivityDetailByActivityId rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.queryActivityDetailByActivityId exception");
        }
        return fictitiousActivityDTO;
    }

    /**
     * 执行活动
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.executeActivity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean executeActivity(ActivityExecuteParam activityExecuteParam) {
        logger.info("DeductionInfoRpcImpl-->executeActivity rpc activityQueryParam={}", JsonUtil.toJSONString(activityExecuteParam));
        try {
            JsfResult<Boolean> result = deductionInfoExportService.executeActivity(activityExecuteParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->executeActivity rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->executeActivity rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.executeActivity exception");
        }
        return false;
    }

    /**
     * 执行活动
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.executeMarketingActivity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ActivityResultDTO executeMarketingActivity(ActivityExecuteParam activityExecuteParam) {
        logger.info("DeductionInfoRpcImpl-->executeMarketingActivity rpc activityQueryParam={}", JsonUtil.toJSONString(activityExecuteParam));
        try {
            JsfResult<ActivityResultDTO> result = deductionInfoExportService.executeMarketingActivity(activityExecuteParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->executeMarketingActivity rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->executeMarketingActivity rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.executeMarketingActivity exception");
        }
        return null;
    }

    /**
     * 查询营销活动 执行明细
     * @param activityAttendDetailQueryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getActivityAttendDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ActivityAttendDetailDTO> getActivityAttendDetail(ActivityAttendDetailQueryParam activityAttendDetailQueryParam) {
        logger.info("DeductionInfoRpcImpl-->getActivityAttendDetail rpc ActivityAttendDetailQueryParam={}", JsonUtil.toJSONString(activityAttendDetailQueryParam));
        try {
            JsfResult<List<ActivityAttendDetailDTO>> result = deductionInfoExportService.getActivityAttendDetail(activityAttendDetailQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getActivityAttendDetail rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getActivityAttendDetail rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.getActivityAttendDetail exception");
        }
        return null;
    }

    /**
     * 查询营销活动 执行明细 通过活动类型集合
     * @param activityAttendDetailQueryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getActivityAttendDetailByActivityTypeList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public LinkedHashMap<Integer,List<ActivityAttendDetailDTO>> getActivityAttendDetailByActivityTypeList(ActivityAttendDetailQueryParam activityAttendDetailQueryParam) {
        logger.info("DeductionInfoRpcImpl-->getActivityAttendDetailByActivityTypeList rpc ActivityAttendDetailQueryParam={}", JsonUtil.toJSONString(activityAttendDetailQueryParam));
        try {
            JsfResult<LinkedHashMap<Integer,List<ActivityAttendDetailDTO>>> result = deductionInfoExportService.getActivityAttendDetailByActivityTypeList(activityAttendDetailQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getActivityAttendDetailByActivityTypeList rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getActivityAttendDetailByActivityTypeList rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.getActivityAttendDetailByActivityTypeList exception");
        }
        return null;
    }

    /**
     * 查询营销活动 周期天数
     *
     * @param activityTypeQueryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getActivityType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ActivityTypeDTO getActivityType(ActivityTypeQueryParam activityTypeQueryParam) {
        logger.info("DeductionInfoRpcImpl-->getActivityType rpc ActivityTypeQueryParam={}", JsonUtil.toJSONString(activityTypeQueryParam));
        try {
            JsfResult<ActivityTypeDTO> result = deductionInfoExportService.getActivityType(activityTypeQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getActivityType rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            throw new BusinessException(RpcResultErrorCode.buildErrorResult(result));
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getActivityType rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call deductionInfoExportService.getActivityType exception");
        }
    }
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getReceivedCouponListByPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ActivityServiceDetailDTO> getReceivedCouponListByPage(ActivityAttendDetailQueryParam param) {
        logger.info("DeductionInfoRpcImpl-->getReceivedCouponListByPage rpc param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<Pagination<ActivityServiceDetailDTO>> result = deductionInfoExportService.getReceivedCouponListByPage(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getReceivedCouponListByPage rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getReceivedCouponListByPage rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call DeductionInfoRpcImpl.getReceivedCouponListByPage exception");
        }

        return null;
    }
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.queryActivityServiceInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ActivityCouponInfoDTO queryActivityServiceInfo(ActivityQueryParam param) {
        logger.info("DeductionInfoRpcImpl-->queryActivityServiceInfo rpc param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<ActivityCouponInfoDTO> result = deductionInfoExportService.queryActivityServiceInfo(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->queryActivityServiceInfo rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->queryActivityServiceInfo rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call DeductionInfoRpcImpl.queryActivityServiceInfo exception");
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getActivityServiceDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ActivityServiceDetailDTO queryActivityServiceInfo(ActivityAttendDetailQueryParam param) {
        logger.info("DeductionInfoRpcImpl-->getActivityServiceDetail rpc param={}", JsonUtil.toJSONString(param));
        try {
            if (!checkActivityAttendDetailQueryParam(param)){
                return null;
            }
            JsfResult<ActivityServiceDetailDTO> result = deductionInfoExportService.getActivityServiceDetail(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->getActivityServiceDetail rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getActivityServiceDetail rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call DeductionInfoRpcImpl.getActivityServiceDetail exception");
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.getReceivedCouponListByActivity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CouponInfoDTO> getReceivedCouponListByActivity(ActivityAttendDetailQueryParam param) {
        logger.info("DeductionInfoRpcImpl-->getReceivedCouponListByActivity rpc param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<CouponInfoDTO>> result = deductionInfoExportService.getCouponsByActivityType(param, RxClientUtil.getNhpClientInfo());
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->getReceivedCouponListByActivity rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call DeductionInfoRpcImpl.getReceivedCouponListByActivity exception");
        }

        return null;
    }
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.queryCouponRights", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CouponRightDTO> queryCouponRights(CouponRightQueryParam param) {
        logger.info("DeductionInfoRpcImpl-->queryCouponRights rpc param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<CouponRightDTO>> result = deductionInfoExtService.queryCouponRights(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->queryCouponRights rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->queryCouponRights rpc,error", e);
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.receiveVirtualCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ActivityResultDTO receiveVirtualCoupon(ActivityExecuteParam param) {
        logger.info("DeductionInfoRpcImpl-->receiveVirtualCoupon rpc param={}", JsonUtil.toJSONString(param));
        ActivityResultDTO dto = new ActivityResultDTO();
        try {
            JsfResult<ActivityResultDTO> result = deductionInfoExtService.receiveVirtualCoupon(param, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->receiveVirtualCoupon rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                dto = result.getData();
            }else {
               dto.setCode(result.getCode());
               dto.setMsg(result.getMsg());
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->receiveVirtualCoupon rpc,error:{}", e.getMessage());
            throw e;
        }
        return dto;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DeductionInfoRpcImpl.queryCouponRightDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponRightDTO queryCouponRightDetail(CouponRightQueryParam queryParam) {
        try {
            logger.info("DeductionInfoRpcImpl-->queryCouponRightDetail rpc param={}", JsonUtil.toJSONString(queryParam));

            JsfResult<CouponRightDTO> result = deductionInfoExtService.queryCouponRightDetail(queryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DeductionInfoRpcImpl-->queryCouponRightDetail rpc result={}", JsonUtil.toJSONString(result));

            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DeductionInfoRpcImpl-->queryCouponRightDetail rpc,error:{}", e.getMessage());
            throw e;
        }
        return null;
    }

    private boolean checkActivityAttendDetailQueryParam(ActivityAttendDetailQueryParam param) {
        if (param == null){
            return false;
        }
        if (StringUtil.isEmpty(param.getUserPin())){
            return false;
        }
        if (param.getActivityId() == null && param.getActivityAttendId() ==null && param.getJdOrderNo() == null){
            return false;
        }
        return true;
    }
}
