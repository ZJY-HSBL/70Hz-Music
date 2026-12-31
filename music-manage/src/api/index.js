import { get, post } from './http'

export const getDashboard = () => get('admin/dashboard')
export const getAdminSession = () => get('admin/session')
export const adminLogout = () => post('admin/logout')
export const getLoginStatus = credentials => post('admin/login', credentials)

export const allType = () => get('type/allType')
export const allStyle = () => get('style/allStyle')

export const getAllSingerPage = params => get('singer/allSingerPage', params)
export const allSinger = () => get('singer/allSingers')
export const setSinger = singer => post('singer/add', singer)
export const updateSinger = singer => post('singer/updateSingerInfo', singer)
export const delSinger = id => get('singer/deleteASinger', { id })

export const AlbumBySinger = albumSinger => get('album/AlbumBySinger', { albumSinger })
export const getAllAlbumPage = params => get('album/getAllAlbumsPage', params)
export const setAlbum = album => post('album/addAlbums', album)
export const updateAlbum = album => post('album/updateAlbum', album)
export const delAlbum = id => get('album/deleteAlbum', { id })
export const getAllAlbum = () => get('album/getAllAlbum')

export const getAllSlidePage = params => get('slide/getAllSlidePage', params)
export const setSlide = slide => post('slide/addSlides', slide)
export const updateSlide = slide => post('slide/updateSlide', slide)
export const delSlide = id => get('slide/deleteASlide', { id })

export const songOfSingerId = params => get('song/singerSongPage', params)
export const addSong = song => post('song/add', song)
export const updateSong = song => post('song/updateSongInfo', song)
export const delSong = id => get('song/deleteASong', { id })
export const allSong = singerId => get('song/allSong', { singerId })

export const getAllSongListPage = params => get('lists/getAllSongListPage', params)
export const getAllRankListPage = params => get('lists/getAllRankListPage', params)
export const setSongList = playlist => post('lists/addSongList', playlist)
export const updateSongList = playlist => post('lists/updateSongList', playlist)
export const delSongList = id => get('lists/deleteASongList', { id })

export const listSongDetail = songListId => get('listSong/getListSong', { songListId })
export const listSongAdd = entry => post('listSong/addSongToSongList', entry)
export const delListSong = (songListId, songId) => get('listSong/deleteASongFromSongList', { songListId, songId })

export const getAllUser = params => get('user/allUserPage', params)
export const setUser = user => post('user/addUser', user)
export const updateUser = user => post('user/updateUserInfo', user)
export const delUser = id => get('user/deleteAUser', { id })

export const getAllCommPage = params => get('comments/allCommPage', params)
export const updateComm = comment => post('comments/updateComm', comment)
export const delComm = id => get('comments/deleteAComm', { id })
