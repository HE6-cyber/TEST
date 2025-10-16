package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.commoncenter.export.domain.AreaStockStateParamVo;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.pop.nethp.auditrx.export.dto.RxSkuDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 处方卡片 - 检查处方药品库存
 *
 * @author shizhanwei3
 * @date 2021-11-01 9:15 上午
 **/
@Slf4j
@Service("pageSupportRxCheckStockInit")
public class PageSupportRxCheckStockInitServiceImpl implements PageSupportInitData {


    @Resource
    private SkuStockServiceRpc skuStockServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        log.info("PageSupportRxCheckStockInitServiceImpl->initData：检查库存-入参：{}", JSONObject.toJSONString(pageSupportContext));
        //List<RxSkuDTO> rxSkuList = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_RX_SKU_INFO, List.class);
        AreaStockStateParamVo areaStockStateParam = new AreaStockStateParamVo();
        areaStockStateParam.setChannelId(3);
        areaStockStateParam.setApp("京东M端");
        Map<String, Map<String, String>> areaStockState = skuStockServiceRpc.queryAreaStockState(areaStockStateParam);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_IS_LACK, true);
        log.info("PageSupportRxCheckStockInitServiceImpl->initData：上下文参数：{}", JSONObject.toJSONString(pageSupportContext));
    }
}
