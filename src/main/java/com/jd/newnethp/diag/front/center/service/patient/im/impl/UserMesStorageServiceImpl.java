package com.jd.newnethp.diag.front.center.service.patient.im.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.im.UserMesStorageService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserMessageStorage;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-05-19 21:13
 */
@Service
public class UserMesStorageServiceImpl implements UserMesStorageService {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserMessageStorage userMessageStorage;

    @Override
    public Boolean addUserMessage(Long diagId,String userPin,String mesValue,Integer mesType) {
        UserMessageStorageDTO userMessageStorageDTO=new UserMessageStorageDTO();
        userMessageStorageDTO.setDiagId(diagId);
        userMessageStorageDTO.setUserPin(userPin);
        userMessageStorageDTO.setMesType(mesType);
        logger.info("UserMesStorageServiceImpl#addUserMessage -> mesType={}",mesType);

        if (mesType == 3) {
            JSONObject jsonObject = JSONObject.parseObject(mesValue);
            logger.info("UserMesStorageServiceImpl#addUserMessage -> jsonObject={}", JsonUtil.toJSONString(jsonObject));

            String  msg = jsonObject.getString("msg");
            String  id = jsonObject.getString("id");
            JSONObject oldPicInfoDTO = new JSONObject();
            oldPicInfoDTO.put("msg", msg);
            oldPicInfoDTO.put("id", id);
            logger.info("UserMesStorageServiceImpl#addUserMessage -> oldPicInfoDTO={}", JsonUtil.toJSONString(oldPicInfoDTO));

            userMessageStorageDTO.setMesValue(oldPicInfoDTO.toJSONString());
        } else if (mesType == 2) {

            JSONObject jsonObject = JSONObject.parseObject(mesValue);
            logger.info("UserMesStorageServiceImpl#addUserMessage -> jsonObject={}", JsonUtil.toJSONString(jsonObject));

            JSONObject jsonObject1 = new JSONObject();
            String originalImgKey = jsonObject.getString("originalImgKey");
            jsonObject1.put("picKey", originalImgKey);

            JSONObject originalPicInfoDTO = new JSONObject();
            Integer originalImgHigh = jsonObject.getInteger("originalImgHeight");
            Integer originalImgWide = jsonObject.getInteger("originalImgWidth");
            String originalUrl = jsonObject.getString("originalImgUrl");

            originalPicInfoDTO.put("originalUrl", originalUrl);
            originalPicInfoDTO.put("picHigh", originalImgHigh);
            originalPicInfoDTO.put("picWide", originalImgWide);
            logger.info("UserMesStorageServiceImpl#addUserMessage -> originalPicInfoDTO={}", JsonUtil.toJSONString(originalPicInfoDTO));


            JSONObject smallPicInfoDTO = new JSONObject();
            Integer compressImgHigh = jsonObject.getInteger("compressImgHeight");
            Integer compressImgWide = jsonObject.getInteger("compressImgWidth");
            String compressImgUrl = jsonObject.getString("compressImgUrl");
            String compressImgShortUrl = jsonObject.getString("compressImgShortUrl");

            smallPicInfoDTO.put("originalUrl", compressImgUrl);
            smallPicInfoDTO.put("compressUrl", compressImgShortUrl);
            smallPicInfoDTO.put("picHigh", compressImgHigh);
            smallPicInfoDTO.put("picWide", compressImgWide);
            logger.info("UserMesStorageServiceImpl#addUserMessage -> smallPicInfoDTO={}", JsonUtil.toJSONString(smallPicInfoDTO));


            jsonObject1.put("originalPicInfoDTO", originalPicInfoDTO);
            jsonObject1.put("smallPicInfoDTO", smallPicInfoDTO);

            userMessageStorageDTO.setMesValue(jsonObject1.toJSONString());
        } else {
            userMessageStorageDTO.setMesValue(mesValue);
        }

        logger.info("UserMesStorageServiceImpl#addUserMessage -> userMessageStorageDTO={}", JsonUtil.toJSONString(userMessageStorageDTO));
        Boolean booleanResult = userMessageStorage.addUserMessage(userMessageStorageDTO);
        logger.info("UserMesStorageServiceImpl#addUserMessage -> booleanResult={}", JsonUtil.toJSONString(booleanResult));
        return booleanResult;
    }

    @Override
    public List<UserMessageStorageDTO> getListUserMessage(Long diagId) {
        UserMessageStorageDTO userMessageStorageDTO=new UserMessageStorageDTO();
        userMessageStorageDTO.setDiagId(diagId);

        List<UserMessageStorageDTO> listUserMessage = userMessageStorage.getListUserMessage(userMessageStorageDTO);
        logger.info("UserMesStorageServiceImpl#getListUserMessage -> booleanResult={}", JsonUtil.toJSONString(listUserMessage));
        return listUserMessage;
    }

}
