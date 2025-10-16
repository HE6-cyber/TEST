package com.jd.newnethp.diag.front.center.service.utils;


import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 到手价优惠券对象转换工具
 *
 * @author zhangyafeng1
 * @date 2025-04-15 14:50
 */
public class FinalPriceCouponDtoConvertor {

    public static final List<FinalPriceCouponDTO> convert(List<CouponDTO> list) {
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        List<FinalPriceCouponDTO> collect = list.stream().filter(Objects::nonNull).map(e -> {
            FinalPriceCouponDTO dto = new FinalPriceCouponDTO();
            BeanUtils.copyProperties(e, dto);
            return dto;
        }).collect(Collectors.toList());
        return collect;
    }
}
