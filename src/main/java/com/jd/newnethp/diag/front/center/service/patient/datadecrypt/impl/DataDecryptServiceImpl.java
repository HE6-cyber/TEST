package com.jd.newnethp.diag.front.center.service.patient.datadecrypt.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.RsaUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DataProcessModel;
import com.jd.newnethp.diag.front.center.common.domain.DataProcessingEncryptionMsgModel;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DataDecryptDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DataDecryptResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.datadecrypt.DataDecryptService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 解密
 * @author zhangkai317
 * @data 2021年08月19日
 */
@Service
public class DataDecryptServiceImpl implements DataDecryptService {
    private Logger logger = LogUtil.getLogger(DataDecryptServiceImpl.class);


    @Autowired
    private DuccUtil duccUtil;

    @Override
    public DataDecryptResultDTO decrypt(DataDecryptDTO dataDecryptDTO) {

        DataDecryptResultDTO dataDecryptResultDTO = new DataDecryptResultDTO();
        Map<String,String> plaintext = new HashMap<>();
        String dataProcessingEncryption = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DATA_PROCESSING_ENCRYPTION_CONFIG,"");
        if(StringUtil.isBlank(dataProcessingEncryption)){
            return dataDecryptResultDTO;
        }
        Map<String, DataProcessingEncryptionMsgModel> encryptionMap = JsonUtil.parseObject(dataProcessingEncryption,new TypeReference<Map<String,DataProcessingEncryptionMsgModel>>(){});
        dataDecryptDTO.getCiphertext().forEach(ciphertext->{
            // 获取加密方式
            String encryptionMode = StringUtil.substringAfterLast(ciphertext,DataProcessModel.SEPARATE);
            // 获取密文
            String realCiphertext = StringUtil.substringBeforeLast(ciphertext,DataProcessModel.SEPARATE);
            DataProcessingEncryptionMsgModel dataProcessingEncryptionMsgModel = encryptionMap.get(encryptionMode);
            if(dataProcessingEncryptionMsgModel != null && StringUtil.isNotBlank(dataProcessingEncryptionMsgModel.getPrivateKey())){
                try {
                    byte[] rsaPrivateKeys = RsaUtil.decryptByPrivateKey(EncodeUtil.decodeBase64(realCiphertext),dataProcessingEncryptionMsgModel.getPrivateKey());
                    String desStr = new String(rsaPrivateKeys, StandardCharsets.UTF_8);
                    plaintext.put(ciphertext,desStr);
                } catch (Exception e) {
                    logger.info("DataDecryptServiceImpl-->decrypt 解密失败 error dataDecryptDTO:{},dataProcessingEncryptionMsgModel:{}",JsonUtil.toJSONString(dataDecryptDTO),JsonUtil.toJSONString(dataProcessingEncryptionMsgModel),e);
                }
            }

        });
        dataDecryptResultDTO.setPlaintext(plaintext);
        return dataDecryptResultDTO;
    }
}
