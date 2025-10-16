package com.jd.newnethp.diag.front.center.service.patient.cps.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.cps.center.export.service.advise.ProductAdviseRuleExportService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 商品咨询实现
 * @author zhangkai317
 * @date 2020-10-12
 */
@Service
public class ProductAdviseServiceImpl implements ProductAdviseService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ProductAdviseRuleExportService productAdviseRuleExportService;

    @Value("${ducc-env}")
    private String env;



    @Override
    public ProductAdviseDTO queryProductAdviseInfoBySkuId(Long skuId,String tenantType) {
        CallerInfo callerInfo = null;
        ProductAdviseDTO productAdviseDTO = null;
        try {
            //开启UMP监控
            callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.patient.cps.impl.ProductAdviseServiceImpl.queryProductAdviseInfoBySkuId");
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoBySkuId skuId:{},tenantType:{}",skuId,tenantType);
            JsfResult<ProductAdviseDTO> jsfResult = productAdviseRuleExportService.queryProductAdviseInfoBySkuId(skuId,tenantType);
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoBySkuId result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                productAdviseDTO = jsfResult.getData();
                return productAdviseDTO;
            }else{
                logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoBySkuId|exception:{}", jsfResult.getMsg());
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
        } catch (BusinessException e) {
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoBySkuId|businessException:{}", e.getMessage());
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        } catch (Throwable t) {
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoBySkuId|err:{}", t.getMessage());
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public ProductAdviseDTO queryProductAdviseInfoByCategoryId(Long categoryId,String tenantType) {
        CallerInfo callerInfo = null;
        ProductAdviseDTO productAdviseDTO = null;
        try {
            //开启UMP监控
            callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.patient.cps.impl.ProductAdviseServiceImpl.queryProductAdviseInfoByCategoryId");
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoByCategoryId categoryId:{},tenantType:{}",categoryId,tenantType);
            JsfResult<ProductAdviseDTO> jsfResult = productAdviseRuleExportService.queryProductAdviseInfoByCategoryId(categoryId,tenantType);
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoByCategoryId result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                productAdviseDTO = jsfResult.getData();
                return productAdviseDTO;
            }else{
                logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoByCategoryId|exception:{}", jsfResult.getMsg());
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
        } catch (BusinessException e) {
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoByCategoryId|businessException:{}", e.getMessage());
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        } catch (Throwable t) {
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
            logger.info("ProductAdviseServiceImpl-->queryProductAdviseInfoByCategoryId|err:{}", t.getMessage());
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

}
