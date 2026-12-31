<template>
  <el-dialog :title="(editing ? '编辑' : '添加') + label" v-model="visible"
    width="510px" :close-on-click-modal="false">
    <el-form v-if="visible" ref="form" :model="form" label-width="100px" size="small" @submit.prevent="save">
      <slot :form="form" :editing="editing" />
    </el-form>
    <template #footer>
      <el-button @click="visible = false" :disabled="saving">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script>
import { unwrap } from '../api/http'

export default {
  name: 'RecordDialog',
  props: {
    label: { type: String, required: true },
    create: { type: Function, required: true },
    update: { type: Function, required: true },
    idKey: { type: String, required: true },
    defaults: { type: Object, required: true }
  },
  data() {
    return { visible: false, saving: false, form: {} }
  },
  computed: {
    editing() { return this.form[this.idKey] != null }
  },
  methods: {
    open(row = {}) {
      // 只复制此表单声明的字段，保留 0 等合法值，避免把上一次编辑的 ID 带入新增请求。
      const draft = { [this.idKey]: row[this.idKey] }
      for (const key of Object.keys(this.defaults)) {
        const value = row[key] == null ? this.defaults[key] : row[key]
        draft[key] = Array.isArray(value) ? value.slice() : value
      }
      this.form = draft
      this.visible = true
    },
    async save() {
      if (this.saving) return
      this.saving = true
      try {
        const valid = await this.$refs.form.validate().catch(() => false)
        if (!valid) return
        const submit = this.editing ? this.update : this.create
        unwrap(await submit({ ...this.form }))
        this.visible = false
        this.$message.success('保存成功')
        this.$emit('saved', this.editing)
      } catch (error) {
        this.$message.error(error.message)
      } finally {
        this.saving = false
      }
    }
  }
}
</script>
