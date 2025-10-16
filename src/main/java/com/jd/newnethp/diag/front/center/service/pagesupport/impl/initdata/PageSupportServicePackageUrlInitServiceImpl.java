package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.AppOrderDetailDTO;
import com.jd.health.management.platform.employee.export.dto.CouponDetailDTO;
import com.jd.health.management.platform.employee.export.dto.ServiceChannelUrlDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.param.OrderQueryParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.healthmanagement.OrderFulfilApiServiceRpc;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Classname PageSupportServicePackageUrlInitServiceImpl
 * @Description 初始化订单服务包url
 * @Date 2022/10/31 6:46 下午
 * @Created by xuheng
 */
@Service("pageSupportServicePackageUrlInit")
public class PageSupportServicePackageUrlInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportServicePackageUrlInitServiceImpl.class);

    @Resource
    private OrderFulfilApiServiceRpc orderFulfilApiServiceRpc;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long orderId = paramMap.get("orderId") != null ? Long.valueOf(paramMap.get("orderId").toString()) : null;
        if (orderId == null){
            return;
        }

        OrderQueryParam orderQueryParam = new OrderQueryParam();
        orderQueryParam.setPin(pageSupportContext.getUserPin());
        orderQueryParam.setOrderId(orderId);
        AppOrderDetailDTO appOrderDetailDTO = orderFulfilApiServiceRpc.queryOrderDetailByOrder(orderQueryParam);
        if (appOrderDetailDTO == null){
            return;
        }

        //todo 复制业务 com.jd.newnethp.diag.front.center.service.patient.order.impl.FamilyDoctorServiceImpl.buildFamilyCardOrderDetailDTO
        String url = geturl(appOrderDetailDTO,orderQueryParam,pageSupportContext.getUserPin());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ORDER_SERVICEPACKAGEURL, url);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ORDER_APPORDERDETAILDTO, appOrderDetailDTO);
    }

    private String geturl(AppOrderDetailDTO appOrderDetailDTO, OrderQueryParam param, String userPin) {
        String url = null;

        //一、用户服务包&用户权益信息列表
        if(appOrderDetailDTO ==null){
            return url;
        }

        List<UserServicePackageDTO> userServicePackageDTOList = appOrderDetailDTO.getUserServicePackageDTOList() ;
        //是否展示"查看我的服务"
        Integer showMyServiceJumpUrl = 0;
        //1、对健管返回的UserServicePackageDTO进行改造，主要设置extendsInfo
        if(CollectionUtil.isNotEmpty(userServicePackageDTOList)){
            for (UserServicePackageDTO servicePackageDTO : userServicePackageDTOList) {
                //1.1、家医个人版url从后台下发
                String string = servicePackageDTO.getTwoLevelCategory() == null ? null : servicePackageDTO.getTwoLevelCategory().toString();
                String provider = servicePackageDTO.getRightProvider() == null ? null : servicePackageDTO.getRightProvider().toString();
                Boolean hasUccConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_TWOLEVELCATEGOR_LIST, string);
                Boolean hasProviderConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_PROVIDER_LIST, provider);
                JSONObject extendsInfo = new JSONObject();
                if(DiagOrderConstants.SERVICE_PACKAGE_FAMILYDOCTOR_PERSONAGE_PROVIDER.equals(servicePackageDTO.getRightProvider())
                        || hasUccConfigByValue || hasProviderConfigByValue){

                    String urlParam = getJDHAppFamilyDoctorPersonageUrl(servicePackageDTO.getRecordId(), servicePackageDTO.getSkuNo(), servicePackageDTO.getCoupon(), param.getOrderId());
                    extendsInfo.put("url",urlParam);
                    //履约方式：1、兑换码、2直冲
                    extendsInfo.put("performanceType",2);
                    extendsInfo.put("isUser",1);
                    url = urlParam;
                }
                //1.2、订单详情要处理的权益provider集合
                String rightProvider = servicePackageDTO.getRightProvider() == null ? "" : servicePackageDTO.getRightProvider().toString();
                //todo 患者端ducc配置  患者中心ducc NEWNETHP_FAMILY_ORDER 也需要兼容新类型
                Boolean rightProviderProcess = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_RIGHT_PROVIDER_LIST, rightProvider);
                if (rightProviderProcess) {
                    if (CollectionUtil.isNotEmpty(servicePackageDTO.getChannelUrlSetFive())) {
                        for (ServiceChannelUrlDTO serviceChannelUr : servicePackageDTO.getChannelUrlSetFive()) {
                            //对立即使用类型的添加url到extendsInfo中，每个package都有个extendsInfo，其中有个url
                            if (!DiagOrderConstants.ORDER_PAGE_CHANNEL_URL_TYPE_H5.equals(serviceChannelUr.getType())) {
                                continue;
                            }
                            url = serviceChannelUr.getUrl();
                            url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(param));
                            extendsInfo.put("url",url);
                        }
                        servicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                    }
                }
                //1.3、对ExtendsInfo做汇总处理
                //这个针对(!rightProviderProcess)情况下没有set的情况
                if(StringUtil.isBlank(servicePackageDTO.getExtendsInfo())){
                    servicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                }else{
                    //综合一下
                    JSONObject extend = JsonUtil.parseObject( servicePackageDTO.getExtendsInfo());
                    extend.putAll(extendsInfo);
                    servicePackageDTO.setExtendsInfo(extend.toJSONString());
                }
                showMyServiceJumpUrl = showMyServiceJumpUrl + (servicePackageDTO.getIsShowMyService() == null ? 0 : servicePackageDTO.getIsShowMyService());
            }
        }

        //2兑换码处理
        List<CouponDetailDTO> couponDetailDTOList = appOrderDetailDTO.getCouponDetailDTOList();
        if(couponDetailDTOList!=null){
            if(userServicePackageDTOList==null){
                userServicePackageDTOList = new ArrayList<>();
            }
            for (CouponDetailDTO detailDTO : couponDetailDTOList) {
                UserServicePackageDTO userServicePackageDTO = new UserServicePackageDTO();

                //家医个人版url从后台下发
                String string = detailDTO.getTwoLevelCategory() == null ? null : detailDTO.getTwoLevelCategory().toString();
                String provider = detailDTO.getRightProvider() == null ? null : detailDTO.getRightProvider().toString();
                Boolean hasUccConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_TWOLEVELCATEGOR_LIST, string);
                Boolean hasProviderConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_PROVIDER_LIST, provider);
                if(DiagOrderConstants.SERVICE_PACKAGE_FAMILYDOCTOR_PERSONAGE_PROVIDER.equals(detailDTO.getRightProvider())
                        || hasUccConfigByValue || hasProviderConfigByValue){
                    JSONObject extendsInfo = new JSONObject();
                    String urlParam = getJDHAppFamilyDoctorPersonageUrl(detailDTO.getRecordId(),detailDTO.getSkuNo(),detailDTO.getCoupon(),param.getOrderId());
                    extendsInfo.put("url",urlParam);
                    url = urlParam;
                    //履约方式：1、兑换码、2直冲
                    extendsInfo.put("performanceType",1);
                    if(     StringUtil.isBlank(detailDTO.getUserPin()) ||
                            detailDTO.getUserPin().equals(userPin)
                    ){
                        extendsInfo.put("isUser",1);
                    }else{
                        extendsInfo.put("isUser",0);
                    }
                    userServicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                }
                showMyServiceJumpUrl = showMyServiceJumpUrl + (detailDTO.getIsShowMyService() == null ? 0 : detailDTO.getIsShowMyService());
                userServicePackageDTOList.add(userServicePackageDTO);
            }
        }

        return url;
    }


    private String getJDHAppFamilyDoctorPersonageUrl(Long recordId, Long skuNo, String coupon, Long orderId) {
        String urlParam = "";
        JSONObject backUrlJsonData = new JSONObject();
        backUrlJsonData.put("category","jump");
        backUrlJsonData.put("des","familyDoctorActivation");
        backUrlJsonData.put("userServicePackageId",recordId);
        backUrlJsonData.put("skuId",skuNo);
        backUrlJsonData.put("couponCode",coupon);
        backUrlJsonData.put("orderId",orderId);
        backUrlJsonData.put("sceneCode","1521");
        try {
            urlParam+= URLEncoder.encode("openApp.jdHealth://virtual?params="+backUrlJsonData.toJSONString(),"utf-8");
        } catch (UnsupportedEncodingException e) {
            logger.error("FamilyDoctorRemoteService-->queryOwnBeneficialsByOrderId,backUrlJsonData:{}",backUrlJsonData.toJSONString(),e);
        }
        return urlParam;
    }
}
