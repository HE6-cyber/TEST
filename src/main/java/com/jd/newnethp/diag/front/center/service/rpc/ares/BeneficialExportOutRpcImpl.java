package com.jd.newnethp.diag.front.center.service.rpc.ares;

import com.jd.health.ares.open.platform.domain.common.JsfResult;
import com.jd.health.ares.open.platform.export.service.BeneficialExportOutService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Classname BeneficialExportOutRpcImpl
 * @Description 阿瑞斯外部权益服务
 * @Date 2024/3/19 7:55 下午
 * @Created by xuheng
 */
@Service
public class BeneficialExportOutRpcImpl implements BeneficialExportOutRpc{
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private BeneficialExportOutService beneficialExportOutService;
    @Override
    @JProfiler(jKey = "FC-rpc-BeneficialExportOutRpcImpl.query", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean query(Map<String, Object> request) {
        logger.info("BeneficialExportOutRpcImpl->query,param={}", JsonUtil.toJSONString(request));
        try {
            if (MapUtils.isEmpty(request)){
                return false;
            }
            /**
             *          {
             * 			"orderNo": "内部订单号",
             * 			"outOrderNo": "外部订单号",
             * 			"equityCode": "权益编码",
             * 			"equityOrg": "机构编码minxin_inquiry/minxin_game"
             *           }
             */
            JsfResult<Boolean> result = beneficialExportOutService.query(request);
            logger.info("BeneficialExportOutRpcImpl->query,result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("BeneficialExportOutRpcImpl->query,param={},e", JsonUtil.toJSONString(request),e);
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-BeneficialExportOutRpcImpl.freeze", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean freeze(Map<String, Object> request) {
        logger.info("BeneficialExportOutRpcImpl->freeze,param={}", JsonUtil.toJSONString(request));
        try {
            if (MapUtils.isEmpty(request)){
                return false;
            }
            /**
             * {
             * 			"orderNo": "内部订单号",
             * 			"outOrderNo": "外部订单号",
             * 			"equityCode": "权益编码",
             * 			"equityOrg": "meixin",
             * 			"extraData":{
             * 			   "orderTime":"2024-03-01 12:00:00",//创建时间
             * 			   "consultationStartTime":"2024-03-01 12:00:00",//开始时间
             * 			   "consultationEndTime":"2024-03-01 12:00:00",//结束时间
             * 			   "consultationStatus":"11"//状态值
             * 			   "consultationStatusDesc":"完成问诊"//状态文字描述
             *                        }* 		}   传状态和状态描述 都要传
             */
            JsfResult<Boolean> result = beneficialExportOutService.freeze(request);
            logger.info("BeneficialExportOutRpcImpl->freeze,result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("BeneficialExportOutRpcImpl->freeze,param={},e", JsonUtil.toJSONString(request),e);
        }
        return false;
    }
}
