package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.google.common.collect.Lists;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.ActivityListUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 义诊服务查询
 * @author zhangkai317
 * @date 2022年07月25日16:42:13
 */
@Component("pageDisplayActivitySkuInit")
public class PageDisplayActivitySkuInit implements PageDisplayInitData {

    @Autowired
    private ActivityService activityService;

    @Resource
    private ActivityListUtil activityListUtil;


    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Long doctorId = pageDisplayContext.find("doctorId",Long.class);
        Long skuId = pageDisplayContext.find("skuId",Long.class);
        if(Objects.isNull(doctorId) || Objects.isNull(skuId)){
            return;
        }
        Map<String, ActivitySkuDTO> doctorActivityInfo = activityService.getDoctorActivityInfo(Lists.newArrayList(doctorId));
        if(MapUtils.isEmpty(doctorActivityInfo)){
            return;
        }
        ActivitySkuDTO activitySkuDTO = doctorActivityInfo.get(doctorId+"-"+skuId);
        if(Objects.isNull(activitySkuDTO)){
            return;
        }
        // 判断是否还有义诊活动
        ActivityListUtil.LimitExplain limit = activityListUtil.checkLimit(pageDisplayContext.getUserPin(), doctorId);
        // 有义诊活动
        if(Objects.equals(ActivityListUtil.LimitExplain.ALL_HAVE.getKey(),limit.getKey())){
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ACTIVITY_SKU_DTO,activitySkuDTO);
        }
    }
}
