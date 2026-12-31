package com.example.musicserver.service.impl;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.example.musicserver.service.SendSms;
import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AliyunSmsSender implements SendSms {
    private final ObjectMapper json;

    @Value("${MUSIC_SMS_KEY_ID:}")
    private String accessKeyId;

    @Value("${MUSIC_SMS_KEY_SECRET:}")
    private String accessKeySecret;

    @Value("${MUSIC_SMS_SIGN:}")
    private String signName;

    @Value("${MUSIC_SMS_TEMPLATE:}")
    private String templateCode;

    @Override
    public boolean isConfigured() {
        return !accessKeyId.isBlank()
                && !accessKeySecret.isBlank()
                && !signName.isBlank()
                && !templateCode.isBlank();
    }

    @Override
    public boolean sendSMS(String phoneNum, String code) {
        DefaultProfile profile =
                DefaultProfile.getProfile("cn-hangzhou", accessKeyId, accessKeySecret);
        IAcsClient client = new DefaultAcsClient(profile);

        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain("dysmsapi.aliyuncs.com");
        request.setSysVersion("2017-05-25");
        request.setSysAction("SendSms");
        request.putQueryParameter("RegionId", "cn-hangzhou");
        request.putQueryParameter("PhoneNumbers", phoneNum);
        request.putQueryParameter("SignName", signName);
        request.putQueryParameter("TemplateCode", templateCode);

        try {
            request.putQueryParameter(
                    "TemplateParam", json.writeValueAsString(Map.of("code", code)));
            CommonResponse response = client.getCommonResponse(request);
            return response.getHttpResponse().isSuccess()
                    && "OK".equals(json.readTree(response.getData()).path("Code").asString());
        } catch (ClientException | tools.jackson.core.JacksonException ex) {
            log.warn("短信平台请求失败，异常类型为 {}", ex.getClass().getSimpleName());
            return false;
        } finally {
            client.shutdown();
        }
    }
}
