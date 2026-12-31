package com.example.musicserver.service;

public interface SendSms {

    boolean isConfigured();

    boolean sendSMS(String phoneNum, String code);
}
