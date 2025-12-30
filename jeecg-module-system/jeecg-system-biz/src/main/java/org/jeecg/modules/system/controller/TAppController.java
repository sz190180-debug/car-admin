package org.jeecg.modules.system.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 设备表
 * @Author: jeecg-boot
 * @Date: 2025-10-15
 * @Version: V1.0
 */
@Tag(name = "APP-管理")
@RestController
@RequestMapping("/app")
@Slf4j
public class TAppController extends JeecgController<TDevice, ITDeviceService> {

    @Autowired
    private RedisUtil redisUtil;

    @Value("${car.app.path:/home/hx-server/car/app}")
    private String appPath;

    @Value("${car.app.fileName:car-admin.apk}")
    private String fileName;

    @IgnoreAuth
    @Operation(summary = "app-获取最新版本号")
    @GetMapping(value = "/version/last")
    public Result<Map<String,String>> getVpnCert() {
        HashMap<String, String> result = new HashMap<>();
        result.put("version",redisUtil.get(CommonConstant.APP_LAST_VERSION).toString());
        result.put("msg",redisUtil.get(CommonConstant.APP_LAST_VERSION_MSG).toString());
        return Result.OK(result);
    }

    /**
     * 下载app
     *
     * @return
     */
    @IgnoreAuth
    @Operation(summary = "app-下载app")
    @GetMapping(value = "/download/app")
    public void getVpnCert(HttpServletResponse response) {
        try {
            Path filePath = Paths.get(String.format("%s/%s", appPath, fileName));
            File file = filePath.toFile();

            // 检查文件是否存在
            if (!file.exists()) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return;
            }

            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + fileName + "\"");
            response.setContentLength((int) file.length());

            // 文件流拷贝
            Files.copy(filePath, response.getOutputStream());
            response.getOutputStream().flush();

        } catch (IOException e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            e.printStackTrace();
        }
    }

}
