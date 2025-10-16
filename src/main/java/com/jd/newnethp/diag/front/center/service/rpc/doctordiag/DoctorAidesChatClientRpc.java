package com.jd.newnethp.diag.front.center.service.rpc.doctordiag;

import com.jdh.doctor.nondiag.chat.dto.ChatInfoDTO;
import com.jdh.doctor.nondiag.chat.param.ChatCreateParam;
import com.jdh.doctor.nondiag.chat.param.ChatQueryParam;

/**
 * 智能医助会话服务
 *
 * @author ludepeng
 * @date 2025/8/4
 */
public interface DoctorAidesChatClientRpc {

    ChatInfoDTO createChat(ChatCreateParam chatCreateParam);

    ChatInfoDTO queryChat(ChatQueryParam chatQueryParam);
}
