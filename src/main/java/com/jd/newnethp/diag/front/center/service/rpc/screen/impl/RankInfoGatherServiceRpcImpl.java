package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.m.core.rank.client.RankInfoGatherService;
import com.jd.m.core.rank.client.dto.NjClientInfo;
import com.jd.m.core.rank.client.dto.gather.ClientParam;
import com.jd.m.core.rank.client.dto.gather.GatherResult;
import com.jd.m.core.rank.client.dto.gather.revert.RevertParam;
import com.jd.m.core.rank.client.dto.gather.revert.RevertRank;
import com.jd.m.core.rank.client.dto.gather.revert.RevertVersion;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RankInfoGatherServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static com.jd.newnethp.diag.front.center.common.constants.FrontConstant.JDOS_APP_NAME_UMP;

@Service
@Slf4j
public class RankInfoGatherServiceRpcImpl implements RankInfoGatherServiceRpc {
    @Autowired
    private RankInfoGatherService rankInfoGatherService;

    public static final String CHANNEL_STR = "PRODUCT_DETAIL";

    public static final String FROM_NAME = "aijingyi";

    @Override
    public RevertRank batchGetReverts(RevertParam revertParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.RankInfoGatherServiceRpcImpl.batchGetReverts");
        try {
            ClientParam clientParam = buildClientParam(FROM_NAME);
            revertParam.setRevertVersion(RevertVersion.VERSION_AFTER_2020618);
            log.info("RankInfoGatherServiceRpcImpl.batchGetReverts revertParam={} clientParam={}", JsonUtil.toJSONString(revertParam), JsonUtil.toJSONString(clientParam));
            if (Objects.isNull(revertParam) || Objects.isNull(revertParam.getQuerys().get(0).getSkuId())) {
                return null;
            }
            GatherResult<RevertRank> gatherResult = rankInfoGatherService.batchGetReverts(clientParam, revertParam);
            log.info("RankInfoGatherServiceRpcImpl.batchGetReverts.gatherResult={}", JsonUtil.toJSONString(gatherResult));
            if (Objects.isNull(gatherResult) || !gatherResult.isSuccess() || gatherResult.getResult() == null) {
                return null;
            }
            return gatherResult.getResult();
        } catch (Exception e) {
            log.error("RankInfoGatherServiceRpcImpl.batchGetReverts error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    private ClientParam buildClientParam(String scene) {
        ClientParam param = new ClientParam();
        param.setSource(JDOS_APP_NAME_UMP);
        param.setClientInfo(buildNjClientInfo());
        param.setForceBot(0); // 非压测流量
        param.setChannelStr(CHANNEL_STR);
        param.setFromName(scene);
//        param.setUserType(1); // PLUS用户
//        param.setFromPage(); // 商详页来源
        return param;
    }

    // 构建客户端信息
    private NjClientInfo buildNjClientInfo() {
        NjClientInfo info = new NjClientInfo();
        info.setClient("apple"); // 或 "apple"
        info.setUuid("1b9ecfe6949e1a4539b33a76358c5cf25963abcc"); // android必填
        info.setOpenudid("1b9ecfe6949e1a4539b33a76358c5cf25963abcc"); // apple必填
        info.setClientVersion("11.2.2"); // 必须>=7.5.2
        //info.setPin("15927262582_p");
        //info.setArea("1_2800_55837_0");
        return info;
    }

}
