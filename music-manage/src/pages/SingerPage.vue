<template>
  <div>
    <PagedTable ref="table" label="歌手" search-label="歌手名" id-key="singerId" filter-key="singerName"
      :fetch-page="list" :delete-item="remove" @create="$refs.editor.open()" @edit="$refs.editor.open($event)">
      <el-table-column label="歌手图片" width="115" align="center">
        <template #default="{ row }">
          <ImageUpload v-model="row.singerPhoto" :action="'/singer/updateSingerPic?id=' + row.singerId" />
        </template>
      </el-table-column>
      <el-table-column prop="singerName" label="歌手" sortable width="130" />
      <el-table-column prop="sex" label="性别" sortable width="85" align="center">
        <template #default="{ row }">{{ sexes[row.sex] || '未知' }}</template>
      </el-table-column>
      <el-table-column prop="location" label="地区" sortable width="100" />
      <el-table-column prop="singerDetails" label="简介" show-overflow-tooltip />
      <el-table-column prop="singerType" label="类型" sortable width="115" />
      <el-table-column label="歌曲管理" width="120" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openSongs(row)">歌曲管理</el-button>
        </template>
      </el-table-column>
    </PagedTable>

    <RecordDialog ref="editor" label="歌手" id-key="singerId" :defaults="defaults" :create="setSinger"
      :update="updateSinger" @saved="$refs.table.load()">
      <template #default="{ form }">
        <el-form-item label="歌手名" prop="singerName" required>
          <el-input v-model.trim="form.singerName" placeholder="请输入歌手名" />
        </el-form-item>
        <el-form-item label="性别" prop="sex" required>
          <el-radio-group v-model="form.sex">
            <el-radio v-for="(sex, id) in sexes" :key="id" :value="id">{{ sex }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="地区" prop="location" required>
          <el-select v-model="form.location" filterable placeholder="请选择地区">
            <el-option-group v-for="group in countries" :key="group.label" :label="group.label">
              <el-option v-for="item in group.options" :key="item.value" :label="item.label" :value="item.label" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="简介" prop="singerDetails" required>
          <el-input v-model.trim="form.singerDetails" placeholder="请输入简介" type="textarea" />
        </el-form-item>
        <el-form-item label="类型" prop="singerType" required>
          <el-select v-model="form.singerType" filterable placeholder="请选择歌手类型">
            <el-option v-for="item in types" :key="item.typeId" :label="item.typeName" :value="item.typeName" />
          </el-select>
        </el-form-item>
        <el-form-item label="头像"><ImageUpload v-model="form.singerPhoto" /></el-form-item>
      </template>
    </RecordDialog>
  </div>
</template>

<script>
import { setSinger, getAllSingerPage, updateSinger, delSinger, allType } from '../api'
import { pageData, unwrap } from '../api/http'
import countries from '../assets/js/countries'
import ImageUpload from '../components/ImageUpload.vue'
import PagedTable from '../components/PagedTable.vue'
import RecordDialog from '../components/RecordDialog.vue'

export default {
  name: 'SingerPage',
  components: { ImageUpload, PagedTable, RecordDialog },
  data() {
    return {
      countries, types: [], sexes: ['女', '男', '组合', '未知'],
      defaults: { singerName: '', sex: 0, singerDetails: '', singerPhoto: '', singerType: '', location: '' }
    }
  },
  async created() {
    try {
      this.types = unwrap(await allType())
    } catch (error) {
      this.$message.error(error.message)
    }
  },
  methods: {
    setSinger,
    updateSinger,
    list(pageNum, pageSize, singerName) {
      return getAllSingerPage({ pageNum, pageSize, singerName }).then(pageData)
    },
    remove(id) { return delSinger(id).then(unwrap) },
    openSongs(row) {
      this.$router.push({ path: '/Song', query: { id: row.singerId, name: row.singerName } })
    }
  }
}
</script>
