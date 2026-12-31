package com.example.musicserver.mapper;

import com.example.musicserver.recommendation.Preference;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 仅加载目标用户及与其有交集的用户，保留这些用户的完整收藏集合用于计算并集。 */
public interface PreferenceMapper {
    @ConstructorArgs({
        @Arg(column = "userId", javaType = int.class),
        @Arg(column = "itemId", javaType = int.class)
    })
    @Select(
            """
            SELECT DISTINCT f.usersong_userid AS userId, f.usersong_songid AS itemId
            FROM usersong f
            WHERE f.usersong_songid IS NOT NULL AND f.usersong_userid IN (
                SELECT peer.usersong_userid FROM usersong peer
                JOIN usersong mine ON peer.usersong_songid = mine.usersong_songid
                WHERE mine.usersong_userid = #{userId}
            )
            """)
    List<Preference> songFavorites(@Param("userId") int userId);

    @ConstructorArgs({
        @Arg(column = "userId", javaType = int.class),
        @Arg(column = "itemId", javaType = int.class)
    })
    @Select(
            """
            SELECT DISTINCT f.userlist_userid AS userId, f.userlist_listid AS itemId
            FROM userlist f
            WHERE f.userlist_listid IS NOT NULL AND f.userlist_userid IN (
                SELECT peer.userlist_userid FROM userlist peer
                JOIN userlist mine ON peer.userlist_listid = mine.userlist_listid
                WHERE mine.userlist_userid = #{userId}
            )
            """)
    List<Preference> playlistFavorites(@Param("userId") int userId);
}
