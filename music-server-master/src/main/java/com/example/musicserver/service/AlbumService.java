package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.AlbumMapper;
import com.example.musicserver.pojo.Album;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.TimeFormats;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumMapper albumMapper;

    public List<Album> queryAlbum(int startIndex, int pageSize) {
        return albumMapper.queryAlbum(startIndex, pageSize);
    }

    public List<Album> queryAlbumByName(String albumName) {
        return albumMapper.queryAlbumByName(albumName);
    }

    public List<Album> albumOfSinger(int singerId) {
        return albumMapper.albumOfSinger(singerId);
    }

    public List<Album> albumRecommend() {
        return albumMapper.albumRecommend();
    }

    public Album queryAlbumById(int albumId) {
        return albumMapper.queryAlbumById(albumId);
    }

    public int countOfAlbum() {
        return albumMapper.countOfAlbum();
    }

    public void addAlbum(Album album) {
        albumMapper.addAlbum(album);
    }

    public void putAlbum(Album album) {
        albumMapper.putAlbum(album);
    }

    public void delAlbum(int albumId) {
        albumMapper.delAlbum(albumId);
    }

    public List<Album> selectAlbumBySinger(Integer albumSinger) {
        return albumMapper.selectList(new QueryWrapper<Album>().eq("album_singer", albumSinger));
    }

    public void addAlbums(Album album) {
        albumMapper.insert(album);
    }

    public IPage<Album> getAllAlbumsPage(int pageSize, int pageNum, String name) {
        QueryWrapper<Album> queryWrapper = new QueryWrapper<>();
        if (name != null && !"".equals(name)) {
            queryWrapper.like("album_name", name);
        }
        return albumMapper.selectPage(Pagination.of(pageNum, pageSize), queryWrapper);
    }

    public Album selectAlbumById(Integer id) {
        return albumMapper.selectById(id);
    }

    public List<Album> selectAllAlbum() {
        return albumMapper.selectList(null);
    }

    public void deleteAlbum(Integer id) {
        Assert.isTrue(id != null && id > 0 && albumMapper.deleteById(id) == 1, "记录不存在");
    }

    public void updateAlbum(Album album) {
        album.setUpdateTime(TimeFormats.now());
        Assert.isTrue(albumMapper.updateById(album) == 1, "记录不存在");
    }
}
