<template>
  <div class="page-container">
    <div class="page-header">
      <h3>{{ isEdit ? '编辑工单' : '创建生产过程工单' }}</h3>
      <button class="btn-back" @click="$router.back()">返回</button>
    </div>

    <div class="form-card">
      <!-- 基本信息 -->
      <h4 class="section-title">基本信息</h4>
      <div class="form-row">
        <label>供应商名称 <span class="required">*</span></label>
        <input v-model="form.supplierName" placeholder="请输入供应商名称" />
      </div>
      <div class="form-row">
        <label>供应商编码 <span class="required">*</span></label>
        <input v-model="form.supplierCode" placeholder="请输入供应商编码" />
      </div>
      <div class="form-row">
        <label>创建人</label>
        <input v-model="form.creatorName" placeholder="请输入创建人" />
      </div>
      <div class="form-row">
        <label>备注</label>
        <textarea v-model="form.remark" placeholder="请输入备注" rows="3"></textarea>
      </div>

      <!-- 报废信息 -->
      <h4 class="section-title" style="margin-top:28px">报废信息</h4>
      <div v-for="(line, idx) in form.scrapLines" :key="idx" class="scrap-line-card">
        <div class="line-header">
          <span>报废行 {{ idx + 1 }}</span>
          <button v-if="form.scrapLines.length > 1" class="btn-del-line" @click="removeLine(idx)">删除此行</button>
        </div>
        <div class="form-row">
          <label>采购类目 <span class="required">*</span></label>
          <select v-model="line.categoryCode" @change="onCategoryChange(idx)">
            <option value="">请选择</option>
            <option v-for="c in categories" :key="c.code" :value="c.code">{{ c.name }}</option>
          </select>
        </div>
        <div class="file-areas">
          <div class="file-item" v-for="f in fileFields" :key="f.key">
            <div class="file-label">
              {{ f.label }}
              <span :class="line.requirements ? (line.requirements[f.reqKey] ? 'tag-req' : 'tag-opt') : 'tag-opt'">
                {{ line.requirements && line.requirements[f.reqKey] ? '必填' : '选填' }}
              </span>
            </div>
            <div class="file-upload">
              <input type="file" :ref="'file_' + f.key + '_' + idx"
                :accept="f.accept"
                @change="(e) => onFileChange(e, idx, f.key)" />
              <span v-if="line.files[f.key]">{{ line.files[f.key].name }}</span>
              <span v-else class="no-file">未选择文件</span>
            </div>
            <p class="file-hint">支持 word/pdf/excel/jpg/png，最大5M</p>
          </div>
        </div>
      </div>

      <button class="btn-add-line" @click="addLine">+ 添加报废行</button>

      <div class="form-actions">
        <button class="btn-save-draft" @click="handleSave">保存</button>
        <button class="btn-submit" @click="handleSubmit">提交</button>
      </div>
    </div>
  </div>
</template>

<script>
import { getSelectOptions } from '../../api/category-config'
import { createOrder, updateOrder, getOrderDetail, uploadFile } from '../../api/production-order'

const FILE_FIELDS = [
  { key: 'handoverForm', label: '残次品报废交接表', reqKey: 'handoverFormRequired', accept: '.doc,.docx,.pdf,.xls,.xlsx,.jpg,.jpeg,.png' },
  { key: 'applicationForm', label: '残次品报废申请表', reqKey: 'applicationFormRequired', accept: '.doc,.docx,.pdf,.xls,.xlsx,.jpg,.jpeg,.png' },
  { key: 'scrapRecord', label: '残次品报废记录', reqKey: 'scrapRecordRequired', accept: '.doc,.docx,.pdf,.xls,.xlsx,.jpg,.jpeg,.png' },
  { key: 'inventoryLedger', label: '残次品库存台账', reqKey: 'inventoryLedgerRequired', accept: '.doc,.docx,.pdf,.xls,.xlsx,.jpg,.jpeg,.png' }
]

export default {
  props: ['id'],
  data() {
    return {
      isEdit: false,
      categories: [],
      fileFields: FILE_FIELDS,
      form: {
        supplierName: '',
        supplierCode: '',
        creatorName: '',
        remark: '',
        scrapLines: [this.emptyLine()]
      }
    }
  },
  async created() {
    const res = await getSelectOptions()
    this.categories = res.data

    if (this.$route.path.includes('/edit/')) {
      this.isEdit = true
      await this.loadOrder()
    }
  },
  methods: {
    emptyLine() {
      return {
        categoryCode: '',
        categoryName: '',
        requirements: null,
        files: {}
      }
    },
    async loadOrder() {
      const id = this.$route.params.id
      const res = await getOrderDetail(id)
      if (!res.data.success) return
      const o = res.data.order
      const lines = res.data.scrapLines || []
      this.form = {
        supplierName: o.supplierName,
        supplierCode: o.supplierCode,
        creatorName: o.creatorName,
        remark: o.remark || '',
        scrapLines: lines.map(l => {
          const cat = this.categories.find(c => c.code === l.categoryCode) || {}
          return {
            id: l.id,
            categoryCode: l.categoryCode,
            categoryName: l.categoryName,
            requirements: cat,
            files: {}
          }
        })
      }
      if (this.form.scrapLines.length === 0) this.form.scrapLines = [this.emptyLine()]
    },
    onCategoryChange(idx) {
      const line = this.form.scrapLines[idx]
      const cat = this.categories.find(c => c.code === line.categoryCode)
      line.categoryName = cat ? cat.name : ''
      line.requirements = cat || null
    },
    addLine() { this.form.scrapLines.push(this.emptyLine()) },
    removeLine(idx) { this.form.scrapLines.splice(idx, 1) },
    onFileChange(e, idx, fileKey) {
      const file = e.target.files[0]
      if (file) {
        if (file.size > 5 * 1024 * 1024) {
          alert('文件大小不能超过5M')
          return
        }
        this.form.scrapLines[idx].files[fileKey] = file
      }
    },
    async uploadAllFiles(orderId) {
      for (let i = 0; i < this.form.scrapLines.length; i++) {
        const line = this.form.scrapLines[i]
        for (const f of FILE_FIELDS) {
          if (line.files[f.key]) {
            const fd = new FormData()
            fd.append('file', line.files[f.key])
            fd.append('scrapLineId', line.id || 0)
            fd.append('fileType', f.key)
            await uploadFile(orderId, fd)
          }
        }
      }
    },
    async handleSave() {
      const res = this.isEdit
        ? await updateOrder(this.$route.params.id, this.form)
        : await createOrder(this.form)
      if (res.data.success) {
        if (!this.isEdit && res.data.id) {
          this.$router.push(`/production-order/edit/${res.data.id}`)
        } else {
          alert('保存成功')
        }
      }
    },
    async handleSubmit() {
      if (!this.form.supplierName || !this.form.supplierCode) {
        alert('请填写供应商名称和编码')
        return
      }
      if (this.form.scrapLines.some(l => !l.categoryCode)) {
        alert('请选择每行报废信息的采购类目')
        return
      }
      let res
      if (this.isEdit) {
        res = await updateOrder(this.$route.params.id, this.form)
      } else {
        res = await createOrder(this.form)
      }
      if (!res.data.success) return

      const orderId = res.data.id || this.$route.params.id
      const { submitOrder } = await import('../../api/production-order')
      const sr = await submitOrder(orderId)
      if (sr.data.success) {
        alert('提交成功')
        this.$router.push('/production-order/list')
      }
    }
  }
}
</script>

<style scoped>
.page-container { padding: 24px; max-width: 900px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 22px; color: #1a1a2e; }
.btn-back { padding: 8px 20px; border: 1px solid #d9d9d9; background: #fff; border-radius: 6px; cursor: pointer; }

.form-card { background: #fff; border-radius: 10px; padding: 28px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.section-title { font-size: 16px; color: #1a1a2e; margin-bottom: 16px; padding-bottom: 8px; border-bottom: 2px solid #FA541C; display: inline-block; }
.form-row { margin-bottom: 16px; }
.form-row label { display: block; margin-bottom: 6px; font-size: 13px; color: #555; }
.form-row input, .form-row select, .form-row textarea {
  width: 100%; padding: 8px 12px; border: 1px solid #d9d9d9; border-radius: 6px; font-size: 13px; outline: none; box-sizing: border-box;
}
.form-row input:focus, .form-row select:focus, .form-row textarea:focus { border-color: #FA541C; }
.required { color: #ff4d4f; }

.scrap-line-card { background: #fafbfc; border: 1px solid #f0f0f0; border-radius: 8px; padding: 18px; margin-bottom: 16px; }
.line-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; font-size: 14px; font-weight: 600; color: #333; }
.btn-del-line { border: none; background: none; color: #ff4d4f; cursor: pointer; font-size: 12px; }

.file-item { margin-top: 10px; padding: 10px; background: #fff; border-radius: 6px; border: 1px dashed #e8e8e8; }
.file-label { font-size: 13px; color: #555; margin-bottom: 6px; display: flex; align-items: center; gap: 8px; }
.file-label .tag-req { color: #ff4d4f; background: #fff2f0; padding: 1px 8px; border-radius: 8px; font-size: 11px; }
.file-label .tag-opt { color: #8c8c8c; background: #fafafa; padding: 1px 8px; border-radius: 8px; font-size: 11px; }
.file-upload { display: flex; align-items: center; gap: 10px; }
.file-upload input[type="file"] { font-size: 12px; }
.no-file { color: #ccc; font-size: 12px; }
.file-hint { font-size: 11px; color: #bbb; margin-top: 4px; }

.btn-add-line { padding: 8px 20px; border: 1px dashed #FA541C; background: none; color: #FA541C; border-radius: 6px; cursor: pointer; width: 100%; margin-bottom: 24px; }
.btn-add-line:hover { background: #fff7f0; }

.form-actions { display: flex; justify-content: flex-end; gap: 12px; }
.btn-save-draft { padding: 10px 28px; border: 1px solid #d9d9d9; background: #fff; border-radius: 8px; cursor: pointer; font-size: 14px; }
.btn-submit { padding: 10px 28px; border: none; background: linear-gradient(135deg, #FA541C, #D4380D); color: #fff; border-radius: 8px; cursor: pointer; font-size: 14px; }
.btn-submit:hover { box-shadow: 0 4px 12px rgba(250,84,28,0.3); }
</style>
