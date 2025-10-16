package com.jd.newnethp.diag.front.center.service.patient.im;

import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-05-19 21:04
 */
public interface UserMesStorageService {

    /**
     *存储用户的消息
     * @param diagId
     * @param userPin
     * @param mesValue
     * @param mesType
     * @return
     */
    Boolean addUserMessage(Long diagId,String userPin,String mesValue,Integer mesType);

    /**
     * 查用户的消息
     * @param diagId
     * @return
     */
    List<UserMessageStorageDTO> getListUserMessage(Long diagId);


}
