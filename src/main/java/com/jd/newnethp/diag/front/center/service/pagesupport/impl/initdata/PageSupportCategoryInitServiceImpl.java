package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 非合作商品配置查询
 * @author fanxinxin
 * @date 2022年06月20日
 */
@Component("pageSupportCategoryInit")
public class PageSupportCategoryInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private ProductInfoRpc productInfoRpc;

    @Autowired
    private ProductAdviseService productAdviseService;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfo == null){
            return;
        }
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(diagInfo.getSkuId()+"");
        logger.info("PageSupportCategoryInitServiceImpl -> initData, skuInfoVO={}", JsonUtil.toJSONString(skuInfoVO));
        if(skuInfoVO == null){
            return;
        }
        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoByCategoryId(Long.valueOf(skuInfoVO.getCid()),"JD8888");
        if(productAdviseDTO == null){
            return;
        }
        productAdviseDTO.setMaterialName("");
        productAdviseDTO.setCooperationOrgName("");
        pageSupportContext.put(PageSupportConstant.CONTEXT_CATEGPRY_INFO, productAdviseDTO);
    }

}
