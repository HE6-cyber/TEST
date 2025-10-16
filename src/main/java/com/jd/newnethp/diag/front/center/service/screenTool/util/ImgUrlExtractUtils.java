package com.jd.newnethp.diag.front.center.service.screenTool.util;



/**
 * @ClassName ImgUrlExtractUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 11:16 2025/5/20
 **/
public class ImgUrlExtractUtils {

    public static String extractImagePaths(String urls) {

        StringBuilder result = new StringBuilder();

        // 以逗号分隔字符串，得到每个单独的 URL
        String[] urlArray = urls.split(",");

        for (String url : urlArray) {
            // 去除可能存在的多余空格
            url = url.trim();
            // 找到 jfs/ 的起始位置
            int startIndex = url.indexOf("jfs/");

            // 如果找到了 jfs/
            if (startIndex != -1) {
                // 提取从 jfs/ 开始到字符串末尾的子字符串
                String imagePath = url.substring(startIndex);
                if (result.length()>0) {
                    result.append(",");
                }
                result.append(imagePath);
            }
        }

        return result.toString();
    }
}
