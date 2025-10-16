package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyAvailableServices;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.SkuTemplatePageQueryParam;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;

/**
 * 可购买服务
 * @author zhangkai317
 * @Date 2022年05月08日
 */
@Component("pageDisplaySurveyAvailableServicesInit")
public class PageDisplaySurveyAvailableServicesInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Long doctorId = pageDisplayContext.find("doctorId", Long.class);
        String tenantType = pageDisplayContext.find("tenantType", String.class);
        Integer channel = pageDisplayContext.find("channel", Integer.class);

        SkuTemplatePageQueryParam skuTemplatePageQueryParam = new SkuTemplatePageQueryParam();
        skuTemplatePageQueryParam.setPageNo(1);
        skuTemplatePageQueryParam.setPageSize(20);
        skuTemplatePageQueryParam.setDoctorId(doctorId);
        skuTemplatePageQueryParam.setBusinessLine(1);
        skuTemplatePageQueryParam.setSkuStatus(8);
        skuTemplatePageQueryParam.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
        Pagination<SurveyTemplateDTO> surveyTemplateDTOPagination = surveyPlanRpcService.querySkuTemplateByPage(skuTemplatePageQueryParam);
        if(Objects.isNull(surveyTemplateDTOPagination) || CollectionUtil.isEmpty(surveyTemplateDTOPagination.getData())){
            logger.info("PageDisplaySurveyAvailableServicesInit-->initData pageData-->isNull!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SURVEY_AVAILABLE_SERVICES_QUERY_FAIL);
        }
        List<SurveyAvailableServices> list = new ArrayList<>();
        List<SurveyTemplateDTO> surveyTemplateDTOS = surveyTemplateDTOPagination.getData();
        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for(SurveyTemplateDTO surveyTemplateDTO : surveyTemplateDTOS){
            SurveyAvailableServices services = new SurveyAvailableServices();
            services.setSurveyTemplateDTO(surveyTemplateDTO);
            String processPrice = this.processPrice(surveyTemplateDTO.getSkuPrice());
            services.setJdPrice(processPrice);
            services.setCurrentPrice(processPrice);
            list.add(services);
            //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
            Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmountSurvery(services,pageDisplayContext.getUserPin(),channel, MDC.get(SystemConstant.RX_LOGID));
            futuresAmount.add(amountFuture);
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("PageDisplaySurveyAvailableServicesInit -> queryCouponedAmount --> future.get", e);
            }
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_AVAILABLE_SERVICES,list);
    }


    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price){
        if(price == null){
            return null;
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0";
        }
        if(new BigDecimal(price.intValue()).compareTo(price)==0){
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        }else{
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }
}

