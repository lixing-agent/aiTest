<template>
  <div class="page-container">
    <div class="page-header">
      <h3>工单详情</h3>
      <div class="header-btns">
        <button v-if="order.status === '待确认'" class="btn-confirm" @click="handleConfirm">确认</button>
        <button v-if="order.status === '待确认'" class="btn-reject" @click="handleReject">拒绝</button>
        <button class="btn-back" @click="$router.back()">返回</button>
      </div>
    </div>

    <!-- 基本信息 -->
    <div class="info-card">
      <h4>基本信息</h4>
      <div class="info-grid">
        <div class="info-item"><label>工单号</label><span>{{ order.orderNo }}</span></div>
        <div class="info-item"><label>状态</label><span :class="statusClass(order.status)">{{ order.status }}</span></div>
        <div class="info-item"><label>供应商名称</label><span>{{ order.supplierName }}</span></div>
        <div class="info-item"><label>供应商编码</label><span>{{ order.supplierCode }}</span></div>
        <div class="info-item"><label>创建人</label><span>{{ order.creatorName || '-' }}</span></div>
        <div class="info-item"><label>创建时间</label><span>{{ formatTime(order.createTime) }}</span></div>
        <div class="info-item full"><label>备注</label><span>{{ order.remark || '-' }}</span></div>
      </div>
    </div>

    <!-- 报废信息 -->
    <div class="info-card" style="margin-top:16px">
      <h4>报废信息</h4>
      <div v-for="(line, idx) in scrapLines" :key="line.id" class="scrap-section">
        <h5>报废行 {{ idx + 1 }} — {{ line.categoryName }}</h5>
        <div class="file-grid">
          <div v-for="f in fileFields" :key="f.key" class="file-row">
            <span class="file-type">{{ f.label }}</span>
            <div class="file-list">
              <span v-for="att in getLineAttachments(line.id, f.key)" :key="att.id" class="file-badge">
                {{ att.fileName }}
                <a :href="`/uploads/production-order/${att.filePath}`" target="_blank" class="dl-link">下载</a>
              </span>
              <span v-if="getLineAttachments(line.id, f.key).length === 0" class="no-file">未上传</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getOrderDetail, confirmOrder, rejectOrder } from '../../api/production-order'

const FILE_FIELDS = [
  { key: 'handoverForm', label: '残次品报废交接表' },
  { key: 'applicationForm', label: '残次品报废申请表' },
  { key: 'scrapRecord', label: '残次品报废记录' },
  { key: 'inventoryLedger', label: '残次品库存台账' }
]

export default {
  data() {
    return {
      order: {},
      scrapLines: [],
      attachments: [],
      fileFields: FILE_FIELDS
    }
  },
  async created() {
    const id = this.$route.params.id
    const res = await getOrderDetail(id)
    if (res.data.success) {
      this.order = res.data.order
      this.scrapLines = res.data.scrapLines || []
      this.attachments = res.data.attachments || []
    }
  },
  methods: {
    statusClass(s) {
      if (s === '待提交') return 'tag-pending'
      if (s === '待确认') return 'tag-confirming'
      if (s === '已完成') return 'tag-done'
      return ''
    },
    formatTime(t) { return t ? t.replace('T', ' ').substring(0, 16) : '' },
    getLineAttachments(lineId, fileType) {
      return this.attachments.filter(a => a.scrapLineId === lineId && a.fileType === fileType)
    },
    async handleConfirm() {
      if (!confirm('确认通过该工单？')) return
      await confirmOrder(this.order.id)
      this.order.status = '已完成'
    },
    async handleReject() {
      if (!confirm('确认拒绝该工单？')) return
      await rejectOrder(this.order.id)
      this.order.status = '待提交'
    }
  }
}
</script>

<style scoped>
.page-container { padding: 24px; max-width: 1000px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 22px; color: #1a1a2e; }
.header-btns { display: flex; gap: 10px; }
.btn-confirm { padding: 8px 22px; background: #52c41a; color: #fff; border: none; border-radius: 6px; cursor: pointer; }
.btn-reject { padding: 8px 22px; background: #ff4d4f; color: #fff; border: none; border-radius: 6px; cursor: pointer; }
.btn-back { padding: 8px 20px; border: 1px solid #d9d9d9; background: #fff; border-radius: 6px; cursor: pointer; }

.info-card { background: #fff; border-radius: 10px; padding: 24px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.info-card h4 { font-size: 16px; color: #1a1a2e; margin-bottom: 16px; padding-bottom: 8px; border-bottom: 2px solid #FA541C; display: inline-block; }
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.info-item { display: flex; }
.info-item.full { grid-column: 1 / -1; }
.info-item label { width: 80px; color: #8c8c8c; font-size: 13px; flex-shrink: 0; }
.info-item span { font-size: 14px; color: #333; }

.tag-pending { color: #faad14; background: #fffbe6; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.tag-confirming { color: #1890ff; background: #e6f7ff; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.tag-done { color: #52c41a; background: #f6ffed; padding: 2px 10px; border-radius: 10px; font-size: 12px; }

.scrap-section { margin-top: 18px; padding: 14px; background: #fafbfc; border-radius: 8px; }
.scrap-section h5 { font-size: 14px; color: #333; margin-bottom: 10px; }
.file-row { display: flex; align-items: center; margin-bottom: 8px; }
.file-type { width: 150px; font-size: 13px; color: #555; flex-shrink: 0; }
.file-list { display: flex; gap: 8px; flex-wrap: wrap; }
.file-badge { font-size: 12px; padding: 2px 10px; background: #e6f7ff; border-radius: 4px; color: #1890ff; }
.file-badge .dl-link { margin-left: 6px; color: #FA541C; text-decoration: none; font-size: 11px; }
.no-file { font-size: 12px; color: #ccc; }
</style>
