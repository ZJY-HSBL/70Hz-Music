package com.example.musicserver.service;

import com.example.musicserver.mapper.FansMapper;
import com.example.musicserver.pojo.Fans;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FansService {

    private final FansMapper fansMapper;

    public List<Fans> getMyFans(int userId) {
        return fansMapper.getMyFans(userId);
    }

    public List<Fans> getMyFocus(int userId) {
        return fansMapper.getMyFocus(userId);
    }

    public int getFocusCount(int userId) {
        return fansMapper.getFocusCount(userId);
    }

    public int getFansCount(int userId) {
        return fansMapper.getFansCount(userId);
    }

    public int userIsFocus(int userId, int myId) {
        return fansMapper.userIsFocus(userId, myId);
    }

    public int userIsFans(int userId, int myId) {
        return fansMapper.userIsFans(userId, myId);
    }

    public int singerIsFocus(int userId, int singerId) {
        return fansMapper.singerIsFocus(userId, singerId);
    }

    public void addFocus(int userId, int myId, int type) {
        fansMapper.addFocus(userId, myId, type);
    }

    public void delFocus(int userId, int myId, int type) {
        fansMapper.delFocus(userId, myId, type);
    }
}
