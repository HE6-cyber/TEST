package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.screen.StoreInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.StoreBaseInfo;
import com.jd.store.common.StoreRequest;
import com.jd.store.common.StoreResponse;
import com.jd.store.domain.store.StoreParam;
import com.jd.store.soa.StoreRpcService;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StoreInfoRpcImpl implements StoreInfoRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private StoreRpcService storeRpcService;


    @AngelEyeInvoker(description = "根据店铺id查询店铺信息")
    @Override
    public StoreBaseInfo queryStoreInfo(Long storeId) {
        try {
            logger.info("StoreInfoRpcImpl.queryStoreInfo start,storeId:{}",storeId);
            StoreRequest<StoreParam> storeRequest = new StoreRequest<>();
            StoreParam storeParam = new StoreParam();
            storeParam.setStoreId(storeId);
            //https://joyspace.jd.com/doc/hitq2MInnRpEc8N4dVK1
            storeParam.setChannelNo("159AD6AB8D0045E5EEA2465F448E2A21");
            storeRequest.setIn(storeParam);
            storeRequest.setOperator(FrontConstant.APP_NAME);
            StoreResponse<com.jd.store.domain.store.StoreBaseInfo> result = storeRpcService.getStoreInfo(storeRequest);
            logger.info("StoreInfoRpcImpl.queryStoreInfo end,result:{}", JsonUtil.toJSONString(result));
            if (result != null && result.getSuccess() && result.getData() != null) {
                com.jd.store.domain.store.StoreBaseInfo data = result.getData();
                StoreBaseInfo storeBaseInfo = new StoreBaseInfo();
                BeanUtils.copyProperties(data,storeBaseInfo);
                logger.info("StoreInfoRpcImpl.queryStoreInfo end,拷贝后实体:{}", JsonUtil.toJSONString(storeBaseInfo));
                return storeBaseInfo;
            }
        } catch (Exception e) {
            logger.error("StoreInfoRpcImpl.queryStoreInfo Error", e);
        }
        return null;
    }
}
