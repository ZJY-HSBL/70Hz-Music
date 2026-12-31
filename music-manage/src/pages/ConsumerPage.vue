<template>
  <div>
    <PagedTable ref="table" label="用户" search-label="用户名" id-key="userId" filter-key="userName"
      :fetch-page="list" :delete-item="remove" @create="$refs.editor.open()" @edit="edit">
      <el-table-column label="头像" width="115" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.userPhoto" :action="'/user/updateUserAvatar?id=' + row.userId" />
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="用户名" sortable />
      <el-table-column prop="account" label="登录账号" sortable />
      <el-table-column prop="userGender" label="性别" sortable width="85">
        <template #default="{ row }">{{ genders[row.userGender] || '未知' }}</template>
      </el-table-column>
      <el-table-column prop="userPhone" label="手机号" sortable width="125" />
      <el-table-column prop="userBirth" label="生日" sortable width="115">
        <template #default="{ row }">{{ birthday(row.userBirth) }}</template>
      </el-table-column>
      <el-table-column prop="userDetails" label="签名" show-overflow-tooltip />
      <el-table-column prop="userStyle" label="兴趣" />
      <el-table-column prop="userArea" label="地区" sortable />
    </PagedTable>

    <RecordDialog ref="editor" label="用户" id-key="userId" :defaults="defaults" :create="save"
      :update="save" @saved="$refs.table.load()">
      <template #default="{ form, editing }">
        <el-form-item prop="userName" label="用户名" required>
          <el-input v-model.trim="form.userName" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="account" label="账号" required>
          <el-input v-model.trim="form.account" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password" :label="editing ? '新密码' : '密码'" :required="!editing">
          <el-input type="password" autocomplete="new-password" v-model="form.password"
            :placeholder="editing ? '留空则保持原密码' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.userGender">
            <el-radio v-for="(text, value) in genders" :key="value" :value="value">{{ text }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="userPhone" label="手机号" :rules="phoneRules">
          <el-input v-model.trim="form.userPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item prop="userBirth" label="生日" required>
          <el-date-picker v-model="form.userBirth" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item prop="userDetails" label="签名" required>
          <el-input v-model.trim="form.userDetails" placeholder="请输入签名" />
        </el-form-item>
        <el-form-item prop="styles" label="兴趣" required>
          <el-select v-model="form.styles" multiple :multiple-limit="3" placeholder="最多选择三项">
            <el-option v-for="item in styles" :key="item.styleId" :label="item.styleName" :value="item.styleName" />
          </el-select>
        </el-form-item>
        <el-form-item prop="userArea" label="地区" required>
          <el-input v-model.trim="form.userArea" placeholder="请选择或填写地区" />
          <el-cascader :options="pcaTextArr" filterable placeholder="选择省市区" @change="form.userArea = $event.join('')" />
        </el-form-item>
        <el-form-item label="头像"><ImageUpload v-model="form.userPhoto" /></el-form-item>
      </template>
    </RecordDialog>
  </div>
</template>

<script>
import { pcaTextArr } from 'element-china-area-data'
import { getAllUser, setUser, updateUser, delUser, allStyle } from '../api'
import { pageData, unwrap } from '../api/http'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'
import RecordDialog from '../components/RecordDialog.vue'

export default {
  name: 'ConsumerPage',
  setup () { return { pcaTextArr } },
  components: { ImageUpload, PagedTable, RecordDialog },
  data() {
    return {
      styles: [], genders: ['女', '男'],
      phoneRules: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }],
      defaults: {
        userName: '', account: '', password: '', userGender: 1, userPhone: '',
        userBirth: '', userDetails: '', styles: [], userArea: '', userPhoto: ''
      }
    }
  },
  async created() {
    try {
      this.styles = unwrap(await allStyle())
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  methods: {
    list(pageNum, pageSize, username) { return getAllUser({ pageNum, pageSize, username }).then(pageData) },
    remove(id) { return delUser(id).then(unwrap) },
    birthday(value) { return value ? String(value).slice(0, 10) : '' },
    edit(row) {
      const styles = (row.userStyle || '').split(',').filter(Boolean)
      this.$refs.editor.open({ ...row, styles, password: '', userBirth: this.birthday(row.userBirth) })
    },
    save({ styles, password, ...user }) {
      const submit = user.userId ? updateUser : setUser
      return submit({ ...user, userStyle: styles.join(','), password: password || undefined })
    }
  }
}
</script>
