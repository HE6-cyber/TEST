package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc;

import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchFloorDTO;

import java.util.List;

/**
 * 楼层管理服务RPC
 *
 * @author dupenglun
 * @date 2021-06-30 15:30
 */
public interface FloorManageRpc {

    /**
     * 根据词获取楼层列表
     * @param word
     * @param wordType
     * @return
     */
    List<MainSearchFloorDTO> getFloorsByWord(String word, Integer wordType);
}
