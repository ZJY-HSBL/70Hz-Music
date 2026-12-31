<template>
  <section class="paged-table">
    <el-form inline size="small" @submit.prevent="search">
      <el-form-item label="搜索全部">
        <el-input v-model.trim="keyword" :placeholder="'请输入' + searchLabel" clearable @clear="search" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" native-type="submit">搜索</el-button>
      </el-form-item>
      <el-form-item label="当前页">
        <el-input v-model.trim="filter" placeholder="筛选关键字" clearable />
      </el-form-item>
      <el-form-item>
        <el-button v-if="$attrs.onCreate" type="primary" :icon="Plus" @click="$emit('create')">添加{{ label }}</el-button>
        <el-button type="danger" :disabled="busy || !selected.length" @click="remove(selected)">批量删除</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="visibleRows" v-loading="busy" :row-key="idKey" size="small" border
      @selection-change="selected = $event">
      <el-table-column type="selection" width="44" />
      <slot />
      <el-table-column label="操作" :width="$attrs.onEdit ? 170 : 90" align="center">
        <template #default="{ row }">
          <el-button v-if="$attrs.onEdit" size="small" type="primary" @click="$emit('edit', row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove([row])">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background class="pagination" :total="total" :page-sizes="[2, 10, 20, 50]"
      :current-page="page" :page-size="size" layout="total, sizes, prev, pager, next, jumper"
      @size-change="resize" @current-change="load" />
  </section>
</template>

<script>
import { Plus, Search } from '@element-plus/icons-vue'
export default {
  setup () { return { Plus, Search } },
  name: 'PagedTable',
  props: {
    label: { type: String, required: true },
    searchLabel: { type: String, required: true },
    idKey: { type: String, required: true },
    filterKey: { type: String, required: true },
    fetchPage: { type: Function, required: true },
    deleteItem: { type: Function, required: true }
  },
  data() {
    return {
      keyword: '', query: '', filter: '', page: 1, size: 10, total: 0,
      rows: [], selected: [], loading: false, deleting: false, request: 0
    }
  },
  computed: {
    busy() { return this.deleting || this.loading },
    visibleRows() {
      return this.rows.filter(row => (row[this.filterKey] || '').includes(this.filter))
    }
  },
  created() {
    this.load()
  },
  methods: {
    search() {
      this.query = this.keyword
      this.filter = ''
      return this.load(1)
    },
    resize(size) {
      this.size = size
      return this.load(1)
    },
    async load(page = this.page) {
      const request = ++this.request
      this.loading = true
      try {
        const { rows, total } = await this.fetchPage(page, this.size, this.query)
        // 翻页和搜索可能同时返回，只展示最后一次请求的结果。
        if (request !== this.request) return
        const last = Math.max(1, Math.ceil(total / this.size))
        if (page > last) return this.load(last)
        this.rows = rows
        this.total = total
        this.page = page
      } catch (error) {
        if (request === this.request) this.$message.error(error.message)
      } finally {
        if (request === this.request) this.loading = false
      }
    },
    async remove(rows) {
      if (this.busy || !rows.length) return
      const ids = rows.map(row => row[this.idKey])
      try {
        await this.$confirm('确认删除选中的 ' + ids.length + ' 条记录？', '删除' + this.label)
      } catch (cancel) {
        return
      }
      this.deleting = true
      let completed = 0
      try {
        for (const id of ids) {
          await this.deleteItem(id)
          completed++
        }
        this.$message.success('已删除 ' + completed + ' 条记录')
      } catch (error) {
        this.$message.error('已删除 ' + completed + ' 条，' + error.message)
      } finally {
        this.deleting = false
        await this.load()
      }
    }
  }
}
</script>

<style scoped>
.paged-table { padding: 20px; background: white; }
.pagination { margin-top: 20px; text-align: right; }
</style>
