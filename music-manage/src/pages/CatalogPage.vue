<template>
  <div class="catalog">
    <PagedTable ref="table" :label="api.label" :search-label="api.label + '名'" id-key="id" filter-key="name"
      :fetch-page="api.list" :delete-item="api.remove" @create="openEditor" @edit="openEditor">
      <el-table-column prop="name" :label="api.label + '名'" sortable align="center">
        <template #default="{ row }"><el-tag type="success">{{ row.name }}</el-tag></template>
      </el-table-column>
      <el-table-column label="是否启用" align="center">
        <template #default="{ row }">
          <el-switch :model-value="row.isShow === 1 ? 1 : 0" :active-value="1" :inactive-value="0" :disabled="saving"
            @change="save({ id: row.id, isShow: $event })" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" sortable align="center" />
      <el-table-column prop="updateTime" label="更新时间" sortable align="center" />
    </PagedTable>

    <el-dialog :title="(form.id ? '编辑' : '添加') + api.label" v-model="editing" width="420px">
      <el-form label-width="90px" @submit.prevent="save(form)">
        <el-form-item :label="api.label + '名'" required>
          <el-input v-model.trim="form.name" :placeholder="'请输入' + api.label + '名'" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.isShow" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editing = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save(form)">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import catalogs from '../api/catalog'
import PagedTable from '../components/PagedTable.vue'

export default {
  name: 'CatalogPage',
  components: { PagedTable },
  props: { kind: { type: String, required: true } },
  data() {
    return { saving: false, editing: false, form: {} }
  },
  computed: {
    api() { return catalogs[this.kind] }
  },
  methods: {
    openEditor(row) {
      this.form = row ? { ...row } : { name: '', isShow: 1 }
      this.editing = true
    },
    async save(item) {
      if (this.saving) return
      if (item.name === '') return this.$message.warning('请输入名称')
      this.saving = true
      try {
        await this.api.save(item)
        this.editing = false
        this.$message.success('保存成功')
        await this.$refs.table.load()
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.saving = false
      }
    }
  }
}
</script>
