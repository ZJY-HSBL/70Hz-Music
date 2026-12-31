import { get, post, unwrap } from './http'

function catalog(kind, resource, label) {
  const idKey = kind + 'Id'
  const nameKey = kind + 'Name'
  const path = kind + '/'
  return {
    label,
    async list(pageNum, pageSize, keyword) {
      const params = { pageNum, pageSize, [nameKey]: keyword }
      const page = unwrap(await get(path + 'all' + resource + 'Page', params))
      const rows = page.records.map(row => ({
        id: row[idKey],
        name: row[nameKey],
        isShow: row.isShow,
        createTime: row.createTime,
        updateTime: row.updateTime
      }))
      return { rows, total: page.total }
    },
    save({ id, name, isShow }) {
      const action = id ? 'update' : 'add'
      return post(path + action + resource, { [idKey]: id, [nameKey]: name, isShow }).then(unwrap)
    },
    remove(id) {
      return get(path + 'deleteA' + resource, { id }).then(unwrap)
    }
  }
}

export default {
  type: catalog('type', 'Type', '类型'),
  style: catalog('style', 'Style', '风格'),
  model: catalog('model', 'Model', '情景模式')
}
