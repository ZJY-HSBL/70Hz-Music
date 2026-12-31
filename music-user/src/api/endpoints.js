import { getUrl } from './client'

export default {
  upload: getUrl('/file/upload?type=image'),
  getRecommendSong: '/lists/getRecommendSong', // 获取协同过滤推荐歌曲
  getRecommendList: '/lists/getRecommendList', // 获取协同过滤推荐歌单
  getAlbumRecommend: '/album/albumRecommend', // 获取随机推荐专辑
  getRankSongByCount: '/song/getRankSong', // 获取热门歌曲
  getRandomSongByCount: '/song/getRandomSong', // 获取随机歌曲
  getUserLikeSong: '/lists/userLikeSong', // 用户收藏歌曲列表
  increasePlayCount: '/song/increasePlayCount', // 增加歌曲播放量
  commentLike: id => '/comments/' + id + '/like',
  allComments: '/comments/allComments', // 获取评论
  addComm: '/comments/addComm', // 添加评论
  delComm: '/comments/delComm', // 删除评论
  allSliders: '/slide/showSlide', // 轮播图
  topLists: '/lists/topLists', // 热门歌单
  recommendLists: '/lists/listByUserStyle', // 用户兴趣歌单
  rankTopLists: '/lists/rankTopLists', // 流行排行榜
  rankYearLists: '/lists/rankYearLists', // 年度排行榜
  allLists: '/lists/allLists', // 获取全部歌单
  listByType: '/lists/listByType', // 通过类型查询歌单
  listById: '/lists/listById', // 歌单内容
  addLists: '/lists/addLists', // 歌单内容
  listByUserId: '/lists/listByUserId', // 我的歌单
  colListByUserId: '/lists/colListByUserId', // 我收藏的歌单
  putList: '/lists/putLists', // 编辑歌单
  isCol: '/lists/isCol', // 进入歌单后判断是否收藏了歌单
  addCol: '/lists/addCol', // 收藏歌单
  delCol: '/lists/delCol', // 取消收藏歌单
  addSongToList: '/lists/addSongToList', // 歌曲添加到歌单
  listByName: '/lists/listByName', // 通过名字查询歌单
  songOfLists: '/song/songOfLists', // 查询歌单的歌曲
  songOfAlbum: '/song/songOfAlbum', // 专辑查询歌曲
  songOfSinger: '/song/songOfSinger', // 根据歌手获取歌曲
  addSongOfUser: '/song/addSongOfUser', // 收藏歌曲
  delSongOfUser: '/song/delSongOfUser', // 取消收藏歌曲
  songByName: '/song/songByName', // 通过名字查询歌曲
  topSinger: '/singer/topSinger', // 推荐歌手
  allSinger: '/singer/allSinger', // 获取歌手
  singerByType: '/singer/singerByType', // 获取歌手
  singerByName: '/singer/singerByName', // 通过名字查询歌手
  albumOfSinger: '/album/albumOfSinger', // 根据歌手获取专辑
  albumById: '/album/albumById', // 查询专辑
  albumByName: '/album/albumByName', // 通过名字查询专辑
  userById: '/user/userById', // tongguoID查询User
  putUser: '/user/putUser', // 修改用户信息
  editModel: '/user/model', // 情景模式选择
  userByName: '/user/userByName', // 通过名字查询用户
  myFocus: '/fans/myFocus', // 获取我的关注
  myFans: '/fans/myFans', // 获取我的粉丝
  focusCount: '/fans/focusCount', // 我的关注数量
  fansCount: '/fans/fansCount', // 我的粉丝数量
  singerIsFocus: '/fans/singerIsFocus', // 判断歌手是否为我的关注
  userIsFocus: '/fans/userIsFocus', // 判断用户是否为我的关注
  userIsFans: '/fans/userIsFans', // 判断用户是否为我的粉丝
  addFocus: '/fans/addFocus', // 添加关注
  delFocus: '/fans/delFocus', // 取消关注
  allType: '/type/allType', // 获取所有歌手类型
  allStyle: '/style/allStyle', // 获取所有风格
  allModel: '/model/allModel', // 获取所有模式
  addModel: '/model/addModel', // 自定义模式
  delSongList: '/lists/delLists' // 删除歌单
}
