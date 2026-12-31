package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.SingerMapper;
import com.example.musicserver.pojo.Singer;
import com.example.musicserver.utils.Pagination;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SingerService {
    private final SongService songService;

    private final SingerMapper singerMapper;

    public List<Singer> queryAllSinger(int startIndex, int pageSize) {
        return singerMapper.queryAllSinger(startIndex, pageSize);
    }

    public List<Singer> topSinger() {
        return singerMapper.topSinger();
    }

    public List<Singer> querySingerByType(int startIndex, int pageSize, String singerType) {
        return singerMapper.querySingerByType(startIndex, pageSize, singerType);
    }

    public List<Singer> querySingerByName(String singerName) {
        return singerMapper.querySingerByName(singerName);
    }

    public int countOfSinger() {
        return singerMapper.countOfSinger();
    }

    public int countOfSingerByType(String singerType) {
        return singerMapper.countOfSingerByType(singerType);
    }

    public Singer querySingerById(int singerId) {
        return singerMapper.querySingerById(singerId);
    }

    public void addSinger(Singer singer) {
        Assert.hasText(singer.getSingerName(), "歌手姓名不能为空");
        singerMapper.insert(singer);
    }

    public List<Singer> getSingerByPicName(String picName) {
        Assert.hasText(picName, "图片名不能为空");
        String name = StringUtils.stripFilenameExtension(StringUtils.getFilename(picName));
        return singerMapper.getSingerByPicName(name);
    }

    public void updateSinger(Singer singer) {
        Assert.isTrue(singerMapper.updateById(singer) == 1, "记录不存在");
    }

    @Transactional
    public void deleteSinger(Integer id) {
        Assert.isTrue(id != null && singerMapper.selectById(id) != null, "歌手不存在");
        songService.deleteSongsBySinger(id);
        Assert.isTrue(singerMapper.deleteById(id) == 1, "删除歌手失败");
    }

    public IPage<Singer> selectAllSingerPage(int pageSize, int pageNum, String singerName) {
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        if (singerName != null && !singerName.equals("")) {
            queryWrapper.like("singer_name", singerName);
        }
        return singerMapper.selectPage(Pagination.of(pageNum, pageSize), queryWrapper);
    }

    public List<Singer> selectAllSinger() {
        return singerMapper.selectList(null);
    }

    public Singer selectSingerById(Integer id) {
        return singerMapper.selectById(id);
    }
}
