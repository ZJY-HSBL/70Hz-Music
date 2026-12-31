-- Self-contained demo. Run only against a new, empty database.
SET NAMES utf8mb4;

CREATE TABLE `admin` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(255) NULL DEFAULT NULL COMMENT '密码',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `album` (
  `album_id` int NOT NULL AUTO_INCREMENT,
  `album_name` varchar(255) NULL DEFAULT NULL,
  `album_singer` int NULL DEFAULT NULL,
  `album_details` varchar(255) NULL DEFAULT NULL,
  `album_time` datetime(0) NULL DEFAULT NULL,
  `update_time` datetime(0) NULL DEFAULT NULL,
  `album_img` varchar(255) NULL DEFAULT NULL,
  PRIMARY KEY (`album_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `comments` (
  `comm_id` int NOT NULL AUTO_INCREMENT,
  `comm_details` varchar(255) NULL DEFAULT NULL,
  `comm_time` datetime(0) NULL DEFAULT NULL,
  `comm_userid` int NULL DEFAULT NULL,
  `reply_targetuserid` int NULL DEFAULT NULL,
  `comm_targetid` int NULL DEFAULT NULL,
  `comm_type` int NULL DEFAULT NULL,
  `up` int NULL DEFAULT NULL,
  `is_show` int NULL DEFAULT NULL,
  PRIMARY KEY (`comm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `fans` (
  `fans_id` int NOT NULL AUTO_INCREMENT,
  `fans_type` int NULL DEFAULT NULL,
  `fans_focusid` int NULL DEFAULT NULL,
  `fans_fansid` int NULL DEFAULT NULL,
  PRIMARY KEY (`fans_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `likecomment` (
  `likecomm_id` int NOT NULL AUTO_INCREMENT,
  `likecomm_userid` int NULL DEFAULT NULL,
  `likecomm_commid` int NULL DEFAULT NULL,
  PRIMARY KEY (`likecomm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `lists` (
  `list_id` int NOT NULL AUTO_INCREMENT,
  `list_title` varchar(255) NULL DEFAULT NULL,
  `list_img` varchar(255) NULL DEFAULT NULL,
  `list_userid` int NULL DEFAULT NULL,
  `list_details` varchar(255) NULL DEFAULT NULL,
  `list_type` varchar(255) NULL DEFAULT NULL,
  `list_playnum` int NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT NULL,
  `update_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`list_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `model` (
  `model_id` int NOT NULL AUTO_INCREMENT COMMENT '主键(模式id）',
  `model_name` varchar(255) NULL DEFAULT NULL COMMENT '模式名称',
  `is_show` int NULL DEFAULT NULL COMMENT '是否启用',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`model_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `singer` (
  `singer_id` int NOT NULL AUTO_INCREMENT,
  `singer_name` varchar(20) NULL DEFAULT NULL,
  `singer_details` varchar(255) NULL DEFAULT NULL,
  `singer_photo` varchar(255) NULL DEFAULT NULL,
  `singer_type` varchar(255) NULL DEFAULT NULL,
  `sex` int NULL DEFAULT NULL,
  `location` varchar(255) NULL DEFAULT NULL,
  PRIMARY KEY (`singer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `slide` (
  `slide_id` int NOT NULL AUTO_INCREMENT,
  `slide_name` varchar(255) NULL DEFAULT NULL,
  `slide_img` varchar(255) NULL DEFAULT NULL,
  `slide_albumid` int NULL DEFAULT NULL,
  `slide_valid` int NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT NULL,
  `update_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`slide_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `song` (
  `song_id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `song_name` varchar(255) NOT NULL COMMENT '歌曲名称',
  `song_singer` int NULL DEFAULT NULL COMMENT '歌手Id',
  `song_filepath` varchar(100) NULL DEFAULT NULL COMMENT '歌曲路径',
  `song_album` int NULL DEFAULT NULL COMMENT '专辑名称',
  `song_pic` varchar(255) NULL DEFAULT NULL COMMENT '歌曲图片',
  `song_lyc` varchar(3000) NULL DEFAULT NULL COMMENT '歌词',
  `style` varchar(20) NULL DEFAULT NULL COMMENT '歌曲风格',
  `play_count` int NULL DEFAULT NULL COMMENT '播放次数',
  `create_time` varchar(100) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(100) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `songlist` (
  `songlist_id` int NOT NULL AUTO_INCREMENT,
  `songlist_listid` int NULL DEFAULT NULL,
  `songlist_songid` int NULL DEFAULT NULL,
  PRIMARY KEY (`songlist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `style` (
  `style_id` int NOT NULL AUTO_INCREMENT,
  `style_name` varchar(255) NULL DEFAULT NULL,
  `is_show` int NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT NULL,
  `update_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`style_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `type` (
  `type_id` int NOT NULL AUTO_INCREMENT COMMENT '主键（类型id）',
  `type_name` varchar(255) NULL DEFAULT NULL COMMENT '类型名称',
  `is_show` int NULL DEFAULT NULL COMMENT '是否启用',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `user` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_name` varchar(255) NULL DEFAULT NULL COMMENT '用户名',
  `account` varchar(255) NULL DEFAULT NULL COMMENT '账户',
  `password` varchar(255) NULL DEFAULT NULL COMMENT '密码',
  `user_phone` varchar(255) NULL DEFAULT NULL COMMENT '电话',
  `user_style` varchar(255) NULL DEFAULT NULL COMMENT '兴趣',
  `user_area` varchar(255) NULL DEFAULT NULL COMMENT '地区',
  `user_details` varchar(255) NULL DEFAULT NULL COMMENT '介绍',
  `user_gender` int NULL DEFAULT NULL COMMENT '性别（1男0女）',
  `user_birth` date NULL DEFAULT NULL COMMENT '生日',
  `user_photo` varchar(255) NULL DEFAULT NULL COMMENT '头像',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `situ_model` varchar(255) NULL DEFAULT NULL COMMENT '情景模式',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `userlist` (
  `userlist_id` int NOT NULL AUTO_INCREMENT COMMENT '用户收藏歌单表',
  `userlist_userid` int NULL DEFAULT NULL,
  `userlist_listid` int NULL DEFAULT NULL,
  PRIMARY KEY (`userlist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `usersong` (
  `usersong_id` int NOT NULL AUTO_INCREMENT,
  `usersong_userid` int NULL DEFAULT NULL,
  `usersong_songid` int NULL DEFAULT NULL,
  PRIMARY KEY (`usersong_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `admin` (id, name, password) VALUES
  (1, 'curator', '{bcrypt}$2a$10$5ElOxBKN31/3/FRWqR1U4uq.YrO6U/EMr7VM7IavfPTlNzeU38.Gq');

INSERT INTO `user` (user_id, user_name, account, password, user_phone, user_style, user_area, user_details, user_gender, user_birth, user_photo, create_time, update_time, situ_model) VALUES
  (1, '小屿', 'listener', '{bcrypt}$2a$10$kmSncA89gCp3eKgYFMqQk.usgL9adof/5v8MfY2Ddp8iG2Ir2UY3.', NULL, '流行', '杭州', '在这里记录喜欢的声音。', 1, NULL, '/demo/cover-1.svg', '2025-09-01 18:00:00', NULL, '学习模式'),
  (2, '阿澄', 'orange', '{bcrypt}$2a$10$6c0VXqcnpr2whPym68juc.4w3PpVW/DrNJihMWRPno9cu/d/9Gw1G', NULL, '民谣', '杭州', '在这里记录喜欢的声音。', 0, NULL, '/demo/cover-2.svg', '2025-09-01 18:00:00', NULL, '学习模式'),
  (3, '南风', 'breeze', '{bcrypt}$2a$10$LcEvjbJYF.EkXQhadrEHeuzItu8EplUWsFiaxnmQJC64IRkahGmhe', NULL, '摇滚', '杭州', '在这里记录喜欢的声音。', 1, NULL, '/demo/cover-3.svg', '2025-09-01 18:00:00', NULL, '学习模式');

INSERT INTO `style` (style_id, style_name, is_show, create_time, update_time) VALUES
  (1, '流行', 1, '2025-09-01 18:00:00', NULL),
  (2, '民谣', 1, '2025-09-01 18:00:00', NULL),
  (3, '摇滚', 1, '2025-09-01 18:00:00', NULL),
  (4, '华语', 1, '2025-09-01 18:00:00', NULL),
  (5, '安静', 1, '2025-09-01 18:00:00', NULL),
  (6, '电子', 1, '2025-09-01 18:00:00', NULL);

INSERT INTO `type` (type_id, type_name, is_show, create_time, update_time) VALUES
  (1, '华语女歌手', 1, '2025-09-01 18:00:00', NULL),
  (2, '华语组合', 1, '2025-09-01 18:00:00', NULL),
  (3, '华语男歌手', 1, '2025-09-01 18:00:00', NULL);

INSERT INTO `model` (model_id, model_name, is_show, create_time, update_time) VALUES
  (1, '学习模式', 1, '2025-09-01 18:00:00', NULL),
  (2, '散步模式', 1, '2025-09-01 18:00:00', NULL),
  (3, '睡前模式', 1, '2025-09-01 18:00:00', NULL);

INSERT INTO `singer` (singer_id, singer_name, singer_details, singer_photo, singer_type, sex, location) VALUES
  (1, '夏枝', '喜欢阳光和琴键。', '/demo/cover-1.svg', '华语女歌手', 0, '中国'),
  (2, '沿岸小组', '在晚风里收集旋律。', '/demo/cover-3.svg', '华语组合', 2, '中国'),
  (3, '林川', '给下班路写一点背景音乐。', '/demo/cover-5.svg', '华语男歌手', 1, '中国');

INSERT INTO `album` (album_id, album_name, album_singer, album_details, album_time, update_time, album_img) VALUES
  (1, '日光信号', 1, '轻盈的键盘短句，适合清晨。', '2025-09-01 18:00:00', NULL, '/demo/cover-1.svg'),
  (2, '晚风航线', 2, '沿着水岸，听一段松弛的旋律。', '2025-09-01 18:00:00', NULL, '/demo/cover-3.svg'),
  (3, '蓝色时刻', 3, '放慢脚步，听城市入夜。', '2025-09-01 18:00:00', NULL, '/demo/cover-5.svg');

INSERT INTO `slide` (slide_id, slide_name, slide_img, slide_albumid, slide_valid, create_time, update_time) VALUES
  (1, '日光信号', '/demo/banner-1.svg', 1, 1, '2025-09-01 18:00:00', NULL),
  (2, '晚风航线', '/demo/banner-2.svg', 2, 1, '2025-09-01 18:00:00', NULL),
  (3, '蓝色时刻', '/demo/banner-3.svg', 3, 1, '2025-09-01 18:00:00', NULL);

INSERT INTO `song` (song_id, song_name, song_singer, song_filepath, song_album, song_pic, song_lyc, style, play_count, create_time, update_time) VALUES
  (1, '清晨站台', 1, '/demo/clip-1.mp3', 1, '/demo/cover-1.svg', '[00:00.00]清晨站台\n[00:04.00]日光信号\n[00:09.00]七十赫兹 · 器乐试听', '流行,华语', 61, '2025-09-01 18:00:00', NULL),
  (2, '第一班车', 1, '/demo/clip-2.mp3', 1, '/demo/cover-2.svg', '[00:00.00]第一班车\n[00:04.00]日光信号\n[00:09.00]七十赫兹 · 器乐试听', '流行,电子', 54, '2025-09-01 18:00:00', NULL),
  (3, '沿岸', 2, '/demo/clip-3.mp3', 2, '/demo/cover-3.svg', '[00:00.00]沿岸\n[00:04.00]晚风航线\n[00:09.00]七十赫兹 · 器乐试听', '民谣,安静', 47, '2025-09-01 18:00:00', NULL),
  (4, '风的方向', 2, '/demo/clip-4.mp3', 2, '/demo/cover-4.svg', '[00:00.00]风的方向\n[00:04.00]晚风航线\n[00:09.00]七十赫兹 · 器乐试听', '民谣,华语', 40, '2025-09-01 18:00:00', NULL),
  (5, '暮色', 3, '/demo/clip-5.mp3', 3, '/demo/cover-5.svg', '[00:00.00]暮色\n[00:04.00]蓝色时刻\n[00:09.00]七十赫兹 · 器乐试听', '摇滚,电子', 33, '2025-09-01 18:00:00', NULL),
  (6, '回声', 3, '/demo/clip-6.mp3', 3, '/demo/cover-6.svg', '[00:00.00]回声\n[00:04.00]蓝色时刻\n[00:09.00]七十赫兹 · 器乐试听', '安静,流行', 26, '2025-09-01 18:00:00', NULL);

INSERT INTO `lists` (list_id, list_title, list_img, list_userid, list_details, list_type, list_playnum, create_time, update_time) VALUES
  (1, '早八路上', '/demo/cover-1.svg', 1, '为你选了3段旋律。', '流行,华语', 191, '2025-09-01 18:00:00', NULL),
  (2, '落日散步', '/demo/cover-2.svg', 2, '为你选了3段旋律。', '民谣,安静', 182, '2025-09-01 18:00:00', NULL),
  (3, '窗边自习', '/demo/cover-3.svg', 3, '为你选了3段旋律。', '流行,安静', 173, '2025-09-01 18:00:00', NULL),
  (4, '骑车穿过夏天', '/demo/cover-4.svg', 1, '为你选了3段旋律。', '摇滚,电子', 164, '2025-09-01 18:00:00', NULL),
  (5, '夜里十一点', '/demo/cover-5.svg', 2, '为你选了3段旋律。', '安静', 155, '2025-09-01 18:00:00', NULL),
  (6, '一小段晴天', '/demo/cover-6.svg', 3, '为你选了3段旋律。', '华语', 146, '2025-09-01 18:00:00', NULL),
  (7, '河岸漫游', '/demo/cover-1.svg', 1, '为你选了3段旋律。', '民谣', 137, '2025-09-01 18:00:00', NULL),
  (8, '城市节奏', '/demo/cover-2.svg', 2, '为你选了3段旋律。', '电子', 128, '2025-09-01 18:00:00', NULL),
  (9, '热歌榜', '/demo/cover-3.svg', 3, '为你选了6段旋律。', '声入人心榜', 119, '2025-09-01 18:00:00', NULL),
  (10, '晚风精选', '/demo/cover-4.svg', 1, '为你选了3段旋律。', '特色音乐榜', 110, '2025-09-01 18:00:00', NULL),
  (11, '我喜欢的音乐', '/demo/cover-5.svg', 1, '为你选了2段旋律。', '收藏', 101, '2025-09-01 18:00:00', NULL),
  (12, '我喜欢的音乐', '/demo/cover-6.svg', 2, '为你选了3段旋律。', '收藏', 92, '2025-09-01 18:00:00', NULL),
  (13, '我喜欢的音乐', '/demo/cover-1.svg', 3, '为你选了3段旋律。', '收藏', 83, '2025-09-01 18:00:00', NULL);

INSERT INTO `songlist` (songlist_id, songlist_listid, songlist_songid) VALUES
  (1, 1, 1),
  (2, 1, 2),
  (3, 1, 4),
  (4, 2, 3),
  (5, 2, 6),
  (6, 2, 4),
  (7, 3, 6),
  (8, 3, 1),
  (9, 3, 3),
  (10, 4, 5),
  (11, 4, 4),
  (12, 4, 2),
  (13, 5, 6),
  (14, 5, 4),
  (15, 5, 1),
  (16, 6, 1),
  (17, 6, 4),
  (18, 6, 5),
  (19, 7, 3),
  (20, 7, 4),
  (21, 7, 6),
  (22, 8, 2),
  (23, 8, 5),
  (24, 8, 1),
  (25, 9, 1),
  (26, 9, 2),
  (27, 9, 3),
  (28, 9, 4),
  (29, 9, 5),
  (30, 9, 6),
  (31, 10, 5),
  (32, 10, 3),
  (33, 10, 4),
  (34, 11, 1),
  (35, 11, 2),
  (36, 12, 1),
  (37, 12, 2),
  (38, 12, 3),
  (39, 13, 2),
  (40, 13, 4),
  (41, 13, 5);

INSERT INTO `usersong` (usersong_id, usersong_userid, usersong_songid) VALUES
  (1, 1, 1),
  (2, 1, 2),
  (3, 2, 1),
  (4, 2, 2),
  (5, 2, 3),
  (6, 3, 2),
  (7, 3, 4),
  (8, 3, 5);

INSERT INTO `userlist` (userlist_id, userlist_userid, userlist_listid) VALUES
  (1, 1, 1),
  (2, 1, 2),
  (3, 2, 1),
  (4, 2, 2),
  (5, 2, 3),
  (6, 3, 2),
  (7, 3, 4);

INSERT INTO `comments` (comm_id, comm_details, comm_time, comm_userid, reply_targetuserid, comm_targetid, comm_type, up, is_show) VALUES
  (1, '开头那几声像列车到站的提示音。', '2025-09-01 18:00:00', 2, NULL, 1, 1, 1, 1),
  (2, '适合傍晚骑车的时候听。', '2025-09-01 18:00:00', 1, NULL, 3, 3, 0, 1);

INSERT INTO `likecomment` (likecomm_id, likecomm_userid, likecomm_commid) VALUES
  (1, 1, 1);

INSERT INTO `fans` (fans_id, fans_type, fans_focusid, fans_fansid) VALUES
  (1, 1, 2, 1);
