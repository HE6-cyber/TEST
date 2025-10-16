package com.jd.newnethp.diag.front.center.service.rpc.homepage.Impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.HomePageNewUserServiceRPC;
import com.jd.newnethp.diag.review.center.export.dto.HomePageNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.service.HomePageNewUserServiceExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liuxiaoye9
 * @date 2024-06-18 14:51
 */
@Service
public class HomePageNewUserServiceRPCImpl implements HomePageNewUserServiceRPC {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 标签外部依赖服务
     */
    @Autowired
    private HomePageNewUserServiceExport homePageNewUserServiceExport;

    /**
     * 查询用户PIN的是否是新人的数据信息
     * @param userPin 用户PIN
     * @return 返回HomePageNewUserDataDTO对象
     * @throws
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-HomePageNewUserServiceRPCImpl.queryDataInfoByUserPinAndTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public HomePageNewUserDataDTO queryDataInfoByUserPinAndTime(String userPin) {
        if(StringUtil.isBlank(userPin)){
            return null;
        }
        try{
            HomePageNewUserDataDTO homePageNewUserDataDTO = new HomePageNewUserDataDTO();
            homePageNewUserDataDTO.setUserPin(userPin);
            logger.info("HomePageNewUserServiceRPCImpl-->queryDataInfoByUserPinAndTime入参homePageNewUserDataDTO={}", JSONObject.toJSONString(homePageNewUserDataDTO));
            Result<HomePageNewUserDataDTO> result = homePageNewUserServiceExport.queryDataInfoByUserPinAndTime(homePageNewUserDataDTO);
            logger.info("HomePageNewUserServiceRPCImpl-->queryDataInfoByUserPinAndTime-result={}", JsonUtil.toJSONString(result));
            return result.getData();
        }catch (Throwable throwable){
            logger.error("HomePageNewUserServiceRPCImpl-->queryDataInfoByUserPinAndTime,exception.e",throwable);
        }
        return null;
    }

}
