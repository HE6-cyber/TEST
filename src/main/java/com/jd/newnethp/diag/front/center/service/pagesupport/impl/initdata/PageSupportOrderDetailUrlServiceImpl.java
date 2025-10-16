package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.trade.JmiDiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 获取订单详情页地址
 * author zhangshaodi
 *
 * @date 2022/12/31 17:31
 */
@Service("pageSupportOrderDetailUrlInit")
public class PageSupportOrderDetailUrlServiceImpl implements PageSupportInitData {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private JmiDiagInfoQueryExportRpc jmiDiagInfoQueryExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private GrayscaleService grayscaleService;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();

        String orderIdString = paramMap.get("orderId")+"";
        //二跳跳转类型是 详情页还是预问诊页面
        String config = paramMap.get("config")==null ? "" : String.valueOf(paramMap.get("config"));
        Long orderId = Long.parseLong(orderIdString);
        String orderDetailUrl = jmiDiagInfoQueryExportRpc.queryOrderDetailUrl(orderId,config);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(Objects.nonNull(diagInfoDTO)){
            Integer businessScene = diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene();

            String switchSceneConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_SWITCH_SCENE_LIST, "{}");
            Map<String, Set<Integer>> switchSceneConfig = JsonUtil.parseObject(switchSceneConfigStr, new TypeReference<Map<String, Set<Integer>>>() {});
            if(switchSceneConfig.get("baseScene").contains(businessScene) || businessScene > 690){
                if(switchSceneConfig.get("finalScene").contains(businessScene) || switchSceneConfig.get("finalProvider").contains(getProvider(diagInfoDTO)) || switchSceneConfig.get("orderType").contains(diagInfoDTO.getOrderType()) || businessScene > 690){
                    if(orderDetailUrl.contains("normalOrderDetail")){
                        orderDetailUrl = orderDetailUrl.replace("normalOrderDetail","nethpOrder");
                    }else if(orderDetailUrl.contains("familyOrderDetail")){
                        orderDetailUrl = orderDetailUrl.replace("familyOrderDetail","nethpOrder");
                    }
                }else if(switchSceneConfig.get("doingScene").contains(businessScene)){
                    PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
                    pageUserABTestDTO.setPageName("orderDetailUserAB");
                    pageUserABTestDTO.setBoolDefaultValue(false);
                    pageUserABTestDTO.setExperimenter(pageSupportContext.getUserPin());
                    PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
                    if(userResult.getGrayscaleResultBool()){
                        String uriParam = null;
                        try{
                            uriParam = URLEncoder.encode(userResult.getBuriedStr(),"UTF-8");
                        }catch (Exception e){
                            logger.info("PageSupportOrderDetailUrlServiceImpl->uriParam error",e);
                        }
                        if(orderDetailUrl.contains("normalOrderDetail")){
                            orderDetailUrl = orderDetailUrl.replace("normalOrderDetail","nethpOrder") +(StringUtil.isBlank(uriParam) ? "" : "&orderDetailAbResult="+uriParam);
                        }else if(orderDetailUrl.contains("familyOrderDetail")){
                            orderDetailUrl = orderDetailUrl.replace("familyOrderDetail","nethpOrder")+ (StringUtil.isBlank(uriParam) ? "" : "&orderDetailAbResult="+uriParam);
                        }
                    }
                }
            }


        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ORDER_DETAIL_URL, orderDetailUrl);
    }

    private Integer getProvider(DiagInfoDTO diagInfoDTO){
        String businessData = diagInfoDTO.getBusinessData();
        if(StringUtil.isBlank(businessData)){
            return null;
        }
        JSONObject bus = JsonUtil.parseObject(businessData);
        List<Integer> providerList = bus.getObject("rightProvider",new TypeReference<List<Integer>>(){});
        if(CollectionUtil.isEmpty(providerList)){
            return null;
        }
        return providerList.get(0);
    }
}
