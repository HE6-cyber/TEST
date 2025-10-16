package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;

import java.util.*;

public class DoctorDetailVegaVideoImg extends SingletonScript {

    /**
     * 默认视频图片
     */
    private static final String defaultVideoImg = "https://img11.360buyimg.com/imagetools/jfs/t1/91221/2/37652/309067/646de772Fefa69de5/e173dfe9024e9ad7.png";
    /**
     * 医生主页视频图片信息
     */
    private static final Map<String, String> doctorVideoPics = new HashMap<>();

    static {
        doctorVideoPics.put("178510119627", "https://img11.360buyimg.com/imagetools/jfs/t1/119230/19/37788/187640/646dd088F1518041c/7b4a61520c47809c.png");
        doctorVideoPics.put("208210438557", "https://img10.360buyimg.com/imagetools/jfs/t1/151154/12/25893/3337868/647da477Fe5344111/138aa01be662ccb7.png");
        doctorVideoPics.put("250410821884", "https://img11.360buyimg.com/imagetools/jfs/t1/72705/23/25370/2896512/647da4a2F8a42bfed/d1a243129c4518c2.png");
        doctorVideoPics.put("267211122048", "https://img10.360buyimg.com/imagetools/jfs/t1/115323/19/38395/1676442/647da4f5F2a80cd6b/3d3599fcae266c4d.png");
        doctorVideoPics.put("270411223063", "https://img14.360buyimg.com/imagetools/jfs/t1/148792/6/32744/3094607/647da515F9bf54207/1b5a3bdab94aaad1.png");
        doctorVideoPics.put("281511466478", "https://img11.360buyimg.com/imagetools/jfs/t1/141578/17/33126/1629418/647da538Fe3525adc/4b7b9d51409305d6.png");
        doctorVideoPics.put("301411952912", "https://img10.360buyimg.com/imagetools/jfs/t1/199550/29/35326/1543967/647da555F89c4b716/49bf0784cb069206.png");
        doctorVideoPics.put("323512342124", "https://img10.360buyimg.com/imagetools/jfs/t1/123616/5/39404/2919640/647da590Fb0f14d37/8b974ecc70c691f4.png");
        doctorVideoPics.put("356013258404", "https://img11.360buyimg.com/imagetools/jfs/t1/136580/13/38402/2298956/647da659F2911a6db/9930b334123a5a58.png");
        doctorVideoPics.put("340012593307", "https://img13.360buyimg.com/imagetools/jfs/t1/91242/33/40772/2283208/647da659Fd609ec57/36c57bb616e627e4.png");
        doctorVideoPics.put("346012631636", "https://img11.360buyimg.com/imagetools/jfs/t1/157564/30/34334/2822053/647da659F8c4b6362/28ef0282b3c75770.png");
        doctorVideoPics.put("223710584127", "https://img14.360buyimg.com/imagetools/jfs/t1/124047/16/40509/407579/6492b6a6F40decbb6/3cfe9695596fe9f9.png");
        doctorVideoPics.put("307312056884", "https://img14.360buyimg.com/imagetools/jfs/t1/210164/18/36489/42325/649298bcFc49566a9/6c1a9af480c42195.jpg");
        doctorVideoPics.put("241710690709", "https://img14.360buyimg.com/imagetools/jfs/t1/127536/30/38955/72652/649298bbF783547e6/987cdf1d149c3b91.jpg");
        doctorVideoPics.put("357113249390", "https://img12.360buyimg.com/imagetools/jfs/t1/222041/14/31391/27978/649298bbFc23eb881/d606775d46cd0ca2.jpg");
        doctorVideoPics.put("302711965016", "https://img10.360buyimg.com/imagetools/jfs/t1/180407/11/29545/50110/649298bbFe594627a/47ac8334d3686044.jpg");
        doctorVideoPics.put("297211897603", "https://img14.360buyimg.com/imagetools/jfs/t1/215213/9/33488/101606/649298bcF434a65df/3d916834bba2e854.jpg");
        doctorVideoPics.put("197810288185", "https://img14.360buyimg.com/imagetools/jfs/t1/88421/29/30126/48022/649298bdFb8a5023c/6f32634661821ad6.jpg");
        doctorVideoPics.put("324312358404", "https://img10.360buyimg.com/imagetools/jfs/t1/113535/35/39284/50307/649298bdFfe6e8479/d2631c64f03c30b1.jpg");
    }

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }
        Long doctorId = originalDoctorDetail.getDoctorId();
        if (Objects.nonNull(doctorId) && doctorVideoPics.containsKey(doctorId.toString())) {
            result.put("doctorVideoPic", doctorVideoPics.get(doctorId.toString()));
        } else {
            result.put("doctorVideoPic", defaultVideoImg);
        }
        return result;
    }
}
