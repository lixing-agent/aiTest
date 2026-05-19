<template>
  <div class="page-container">
    <div class="page-header">
      <h3>采购类目配置</h3>
      <p>配置各采购类目下生产过程关联文件的必填规则</p>
    </div>
    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>类目编码</th>
            <th>类目名称</th>
            <th>报废交接表</th>
            <th>报废申请表</th>
            <th>报废记录</th>
            <th>库存台账</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id">
            <td>{{ item.categoryCode }}</td>
            <td>{{ item.categoryName }}</td>
            <td><span :class="item.handoverFormRequired ? 'tag-required' : 'tag-optional'">{{ item.handoverFormRequired ? '必填' : '选填' }}</span></td>
            <td><span :class="item.applicationFormRequired ? 'tag-required' : 'tag-optional'">{{ item.applicationFormRequired ? '必填' : '选填' }}</span></td>
            <td><span :class="item.scrapRecordRequired ? 'tag-required' : 'tag-optional'">{{ item.scrapRecordRequired ? '必填' : '选填' }}</span></td>
            <td><span :class="item.inventoryLedgerRequired ? 'tag-required' : 'tag-optional'">{{ item.inventoryLedgerRequired ? '必填' : '选填' }}</span></td>
            <td><button class="btn-edit" @click="editRow(item)">编辑</button></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <h4>编辑配置 - {{ form.categoryCode }}</h4>
        <div class="form-row">
          <label>类目名称</label>
          <input v-model="form.categoryName" />
        </div>
        <div class="form-row">
          <label>残次品报废交接表</label>
          <select v-model="form.handoverFormRequired">
            <option :value="0">选填</option>
            <option :value="1">必填</option>
          </select>
        </div>
        <div class="form-row">
          <label>残次品报废申请表</label>
          <select v-model="form.applicationFormRequired">
            <option :value="0">选填</option>
            <option :value="1">必填</option>
          </select>
        </div>
        <div class="form-row">
          <label>残次品报废记录</label>
          <select v-model="form.scrapRecordRequired">
            <option :value="0">选填</option>
            <option :value="1">必填</option>
          </select>
        </div>
        <div class="form-row">
          <label>残次品库存台账</label>
          <select v-model="form.inventoryLedgerRequired">
            <option :value="0">选填</option>
            <option :value="1">必填</option>
          </select>
        </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showModal = false">取消</button>
          <button class="btn-save" @click="handleSave">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getConfigList, saveConfig } from '../../api/category-config'

export default {
  data() {
    return { list: [], showModal: false, form: {} }
  },
  created() { this.loadList() },
  methods: {
    async loadList() {
      const res = await getConfigList()
      this.list = res.data
    },
    editRow(item) {
      this.form = { ...item }
      this.showModal = true
    },
    async handleSave() {
      await saveConfig(this.form)
      this.showModal = false
      this.loadList()
    }
  }
}
</script>

<style scoped>
.page-container { padding: 24px; max-width: 1200px; margin: 0 auto; }
.page-header { margin-bottom: 24px; }
.page-header h3 { font-size: 22px; color: #1a1a2e; margin-bottom: 6px; }
.page-header p { color: #999; font-size: 13px; }
.table-wrapper { background: #fff; border-radius: 10px; padding: 20px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
table { width: 100%; border-collapse: collapse; }
th, td { text-align: left; padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 14px; }
th { color: #8c8c8c; font-weight: 500; }
.tag-required { color: #ff4d4f; background: #fff2f0; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.tag-optional { color: #8c8c8c; background: #fafafa; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.btn-edit { padding: 4px 14px; background: none; border: 1px solid #d9d9d9; border-radius: 4px; cursor: pointer; font-size: 13px; color: #666; }
.btn-edit:hover { border-color: #FA541C; color: #FA541C; }

.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: #fff; border-radius: 10px; padding: 28px; width: 420px; }
.modal-card h4 { margin-bottom: 20px; color: #1a1a2e; }
.form-row { margin-bottom: 14px; display: flex; align-items: center; }
.form-row label { width: 140px; font-size: 13px; color: #555; flex-shrink: 0; }
.form-row input, .form-row select { flex: 1; height: 36px; padding: 0 10px; border: 1px solid #d9d9d9; border-radius: 6px; font-size: 13px; outline: none; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.btn-cancel { padding: 8px 20px; border: 1px solid #d9d9d9; background: #fff; border-radius: 6px; cursor: pointer; }
.btn-save { padding: 8px 20px; border: none; background: #FA541C; color: #fff; border-radius: 6px; cursor: pointer; }
</style>
