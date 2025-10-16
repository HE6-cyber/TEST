package com.jd.newnethp.diag.front.center.service.rpc.Advert;

import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertInfoResult;
import com.jd.material.jsf.data.advert.AdvertParam;

import java.util.List;

/**
 * 广告组接口
 */
public interface AdvertInfoServiceRpc {

    /**
     * 根据id广告组列表查询广告组指定场次
     * https://cf.jd.com/pages/viewpage.action?pageId=77702236
     * @return
     */
    AdvertGroupResult queryMaterialAdvertById(String id);

    /**
     * 根据ids广告组列表批量查询广告组指定场次
     * https://cf.jd.com/pages/viewpage.action?pageId=77702236
     * @return
     */
    List<AdvertGroupResult> queryMaterialAdverts(List<String> ids);
}
