package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.m.core.rank.client.dto.gather.revert.RevertParam;
import com.jd.m.core.rank.client.dto.gather.revert.RevertRank;

public interface RankInfoGatherServiceRpc {

    RevertRank batchGetReverts(RevertParam revertParam);
}