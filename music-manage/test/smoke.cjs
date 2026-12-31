// 运行前先启动三个服务。账号由环境变量注入，保存操作在浏览器内模拟。
const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { chromium } = require('playwright-core')

const user = 'http://127.0.0.1:8088'
const admin = 'http://127.0.0.1:8889'
const { TEST_USER, TEST_USER_PASSWORD, TEST_ADMIN, TEST_ADMIN_PASSWORD } = process.env
let browser

before(async () => {
  browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--mute-audio'] })
})
after(async () => {
  if (browser) await browser.close()
})

async function openPage(t, url) {
  const page = await browser.newPage({ viewport: { width: 1440, height: 930 } })
  const failures = []
  // 只读回归禁止业务写入，包括旧版通过 GET 调用的删除接口。
  await page.route('http://127.0.0.1:8081/**', route => {
    const request = route.request()
    const { pathname } = new URL(request.url())
    const sessionAction = /^\/(admin|user)\/(login|logout)$/.test(pathname)
    const read = ['GET', 'HEAD', 'OPTIONS'].includes(request.method())
    const mutation = /^\/(?!file\/)[^/]+\/(add|delete|del|update|put|set)/i.test(pathname)
    if (sessionAction || (read && !mutation)) return route.continue()
    failures.push('页面加载产生了写请求 ' + pathname)
    return route.abort()
  })
  page.setDefaultTimeout(15000)
  page.on('pageerror', error => failures.push(error.message))
  page.on('response', response => {
    const { pathname } = new URL(response.url())
    if (response.status() >= 500) failures.push(pathname)
  })
  page.on('request', request => {
    if (new URL(request.url()).searchParams.has('password')) failures.push('请求 URL 中含密码')
  })
  t.after(async () => {
    await page.close()
    assert.deepEqual(failures, [])
  })
  await page.goto(url)
  return page
}

test('首页、歌单、评论和播放页', async t => {
  const page = await openPage(t, user)
  await page.locator('.el-carousel__item.is-active img').waitFor()
  await page.locator('.meunImage').first().click()
  await page.locator('.el-table__row').first().locator('td').nth(2).dblclick()
  await page.waitForFunction(() => {
    const audio = document.querySelector('audio')
    return audio && !audio.paused && audio.currentTime > 0 && audio.duration > 0
  })
  const comments = page.waitForResponse(r => new URL(r.url()).pathname === '/comments/allComments')
  await page.locator('.selectTop').getByText('评论').click()
  assert.equal((await (await comments).json()).code, '200')
  await page.locator('.comments textarea').waitFor()
  await page.locator('.audioIndo > img').first().click()
  await page.locator('.song-lyric').waitFor()
  await page.locator('.playSong .comments').waitFor()
  const title = await page.locator('.audioIndo .musicName span').first().innerText()
  assert.ok(title.trim())
  await page.reload()
  await page.locator('.playSong .comments').waitFor()
  assert.equal(await page.locator('.audioIndo .musicName span').first().innerText(), title)
})

test('用户登录、刷新后恢复会话、推荐和退出', { skip: !TEST_USER || !TEST_USER_PASSWORD }, async t => {
  const page = await openPage(t, user + '/login')
  await page.getByPlaceholder('账号', { exact: true }).fill(TEST_USER)
  await page.getByPlaceholder('密码', { exact: true }).fill(TEST_USER_PASSWORD)
  const login = page.waitForResponse(r => new URL(r.url()).pathname === '/user/login')
  await page.locator('.loginBtn:visible button').first().click()
  const response = await login
  assert.equal(response.request().method(), 'POST')
  assert.equal('password' in (await response.json()).data.user, false)
  await page.waitForURL(user + '/')
  await page.goto(user + '/recommend')
  await page.locator('.userPhoto').waitFor()
  await page.locator('.rankInfoBox .el-table__row').first().waitFor()
  const cookies = await page.context().cookies()
  assert.ok(cookies.some(cookie => cookie.name === 'MUSIC_SESSION' && cookie.httpOnly))
  assert.ok(cookies.every(cookie => cookie.name !== 'password'))
  await page.locator('.userPhoto').hover()
  await page.getByText('退出登录', { exact: true }).click()
  await page.waitForURL(user + '/login')
  await page.reload()
  await page.getByText('登录/注册', { exact: true }).waitFor()
})

test('管理员会话、仪表盘、分页列表、编辑表单和按歌单查看评论', { skip: !TEST_ADMIN || !TEST_ADMIN_PASSWORD }, async t => {
  const page = await openPage(t, admin)
  await page.getByPlaceholder('用户名').first().fill(TEST_ADMIN)
  await page.getByPlaceholder('密码').first().fill(TEST_ADMIN_PASSWORD)
  const dashboard = page.waitForResponse(r => new URL(r.url()).pathname === '/admin/dashboard')
  await page.locator('.login-btn button').click()
  await page.waitForURL('**/#/Info')
  const overview = (await (await dashboard).json()).data
  assert.ok(overview.totals.songs > 0)
  assert.equal(Object.keys(overview.totals).length, 5)
  assert.equal(await page.locator('.total strong').innerText(), String(overview.totals.albums))
  await page.locator('.charts figure canvas').nth(5).waitFor()
  const menus = {
    Singer: '/singer/allSingerPage',
    Type: '/type/allTypePage',
    Style: '/style/allStylePage',
    Model: '/model/allModelPage',
    Consumer: '/user/allUserPage',
    Album: '/album/getAllAlbumsPage',
    Slide: '/slide/getAllSlidePage',
    'Song?id=1': '/song/singerSongPage',
    Comments: '/comments/allCommPage',
    RankList: '/lists/getAllRankListPage',
    SongList: '/lists/getAllSongListPage'
  }
  const nextResponse = path => page.waitForResponse(r => new URL(r.url()).pathname === path)
  for (const [route, path] of Object.entries(menus)) {
    const result = nextResponse(path)
    await page.goto(admin + '/#/' + route)
    const { data } = await (await result).json()
    assert.ok(data.records.length > 0, route)
    const row = page.locator('.el-table__row').first()
    await row.waitFor()
    if (['Comments', 'Slide', 'Type', 'Style', 'Model'].includes(route)) {
      const values = data.records.map(item => (route === 'Slide' ? item.slideValid : item.isShow) === 1)
      const switches = page.locator('.el-table__row .el-switch')
      assert.deepEqual(await switches.evaluateAll(nodes => nodes.map(n => n.classList.contains('is-checked'))), values)
    }
    if (route === 'Comments') continue
    const record = data.records[0]
    if (['Type', 'Style', 'Model'].includes(route)) {
      await row.getByText(record[route.toLowerCase() + 'Name'], { exact: true }).waitFor()
    }
    await row.getByText('编辑', { exact: true }).click()
    const dialog = page.locator('.el-dialog:visible')
    await dialog.locator('input.el-input__inner').first().waitFor()
    if (route === 'Album') {
      assert.equal(await dialog.getByPlaceholder('请输入专辑名').inputValue(), record.albumName)
      assert.equal(await dialog.getByPlaceholder('选择日期').inputValue(), (record.albumTime || '').slice(0, 10))
    }
    if (route === 'Consumer') {
      assert.equal(await dialog.getByPlaceholder('留空则保持原密码').inputValue(), '')
      assert.equal('password' in record, false)
    }
    if (route === 'RankList' || route === 'SongList') {
      assert.equal(await dialog.getByPlaceholder('请输入标题').inputValue(), record.listTitle)
      const selection = dialog.locator('.el-select')
      if (route === 'SongList') {
        const tags = (record.listType || '').split(',').filter(Boolean)
        assert.deepEqual(await selection.locator('.el-tag__content').allTextContents(), tags)
      } else {
        assert.equal(await selection.locator('.el-tag').count(), 0)
        assert.ok((await selection.innerText()).includes(record.listType))
      }
    }
    if (route === 'Album') {
      // 核对 Vue 的表单绑定和提交内容，绝不把测试修改发送到演示库。
      const endpoint = 'http://127.0.0.1:8081/album/updateAlbum'
      let submitted
      await page.route(endpoint, intercepted => {
        submitted = intercepted.request().postDataJSON()
        return intercepted.fulfill({ json: { code: '1' } })
      }, { times: 1 })
      await dialog.getByPlaceholder('请输入专辑名').fill('回归测试专辑')
      const refresh = nextResponse(path)
      await dialog.getByText('保存', { exact: true }).click()
      await refresh
      assert.equal(submitted.albumId, record.albumId)
      assert.equal(submitted.albumName, '回归测试专辑')
      assert.equal(submitted.albumImg, record.albumImg)
      assert.equal(submitted.albumTime, record.albumTime.slice(0, 10))
    } else {
      await dialog.getByText('取消', { exact: true }).click()
    }
    if (route === 'SongList') {
      const scoped = nextResponse(menus.Comments)
      await row.getByText('评论', { exact: true }).click()
      const response = await scoped
      assert.equal(new URL(response.url()).searchParams.get('playlistId'), String(record.listId))
      const comments = (await response.json()).data.records
      assert.ok(comments.every(item => item.commType === 1 && item.commTargetId === record.listId))
      const tracks = nextResponse('/listSong/getListSong')
      await page.goto(admin + '/#/ListSong?id=' + record.listId)
      assert.ok(Array.isArray((await (await tracks).json()).data))
      await page.getByText('添加歌曲', { exact: true }).first().click()
      await dialog.getByRole('combobox').first().waitFor()
      await dialog.getByText('取消', { exact: true }).click()
    }
  }
  await page.locator('.user-name .el-dropdown-link').click()
  await page.getByText('退出登录', { exact: true }).click()
  await page.waitForURL('**/#/')
  const session = await page.request.get('http://127.0.0.1:8081/admin/session')
  assert.equal(session.status(), 401)
})

test('游客不能读取管理端用户列表', async t => {
  const page = await openPage(t, admin)
  const response = await page.request.get('http://127.0.0.1:8081/user/allUserPage?pageNum=1&pageSize=10')
  assert.equal(response.status(), 401)
  const dashboard = await page.request.get('http://127.0.0.1:8081/admin/dashboard')
  assert.equal(dashboard.status(), 401)
})
