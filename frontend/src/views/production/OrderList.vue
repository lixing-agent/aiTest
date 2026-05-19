<template>
  <div class="page-container">
    <div class="page-header">
      <h3>生产过程工单</h3>
      <button class="btn-create" @click="$router.push('/production-order/create')">+ 创建工单</button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <input v-model="filters.orderNo" placeholder="工单号" />
      <select v-model="filters.status">
        <option value="">全部状态</option>
        <option>待提交</option>
        <option>待确认</option>
        <option>已完成</option>
      </select>
      <input v-model="filters.supplierName" placeholder="供应商名称" />
      <input type="date" v-model="filters.startTime" />
      <input type="date" v-model="filters.endTime" />
      <button class="btn-search" @click="search">查询</button>
      <button class="btn-reset" @click="reset">重置</button>
    </div>

    <!-- 列表 -->
    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>工单号</th>
            <th>状态</th>
            <th>供应商名称</th>
            <th>供应商编码</th>
            <th>创建人</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id">
            <td class="order-no">{{ item.orderNo }}</td>
            <td><span :class="statusClass(item.status)">{{ item.status }}</span></td>
            <td>{{ item.supplierName }}</td>
            <td>{{ item.supplierCode }}</td>
            <td>{{ item.creatorName }}</td>
            <td>{{ formatTime(item.createTime) }}</td>
            <td class="actions">
              <button @click="$router.push(`/production-order/detail/${item.id}`)">查看</button>
              <button v-if="item.status === '待提交'" @click="$router.push(`/production-order/edit/${item.id}`)">编辑</button>
              <button v-if="item.status === '待提交'" class="btn-submit" @click="handleSubmit(item.id)">提交</button>
              <button v-if="item.status === '待确认'" class="btn-confirm" @click="handleConfirm(item.id)">确认</button>
              <button v-if="item.status === '待确认'" class="btn-reject" @click="handleReject(item.id)">拒绝</button>
            </td>
          </tr>
          <tr v-if="list.length === 0">
            <td colspan="7" class="empty">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > pageSize">
      <button :disabled="page <= 1" @click="page--; loadData()">上一页</button>
      <span>第 {{ page }} / {{ Math.ceil(total / pageSize) }} 页</span>
      <button :disabled="page >= Math.ceil(total / pageSize)" @click="page++; loadData()">下一页</button>
    </div>
  </div>
</template>

<script>
import { getOrderList, submitOrder, confirmOrder, rejectOrder } from '../../api/production-order'

export default {
  data() {
    return {
      list: [],
      total: 0,
      page: 1,
      pageSize: 10,
      filters: { orderNo: '', status: '', supplierName: '', startTime: '', endTime: '' }
    }
  },
  created() { this.loadData() },
  methods: {
    async loadData() {
      const res = await getOrderList({ ...this.filters, page: this.page, pageSize: this.pageSize })
      this.list = res.data.list
      this.total = res.data.total
    },
    search() { this.page = 1; this.loadData() },
    reset() { this.filters = { orderNo: '', status: '', supplierName: '', startTime: '', endTime: '' }; this.search() },
    statusClass(s) {
      if (s === '待提交') return 'tag-pending'
      if (s === '待确认') return 'tag-confirming'
      if (s === '已完成') return 'tag-done'
      return ''
    },
    formatTime(t) { return t ? t.replace('T', ' ').substring(0, 16) : '' },
    async handleSubmit(id) {
      if (!confirm('确认提交该工单？')) return
      await submitOrder(id)
      this.loadData()
    },
    async handleConfirm(id) {
      if (!confirm('确认通过该工单？')) return
      await confirmOrder(id)
      this.loadData()
    },
    async handleReject(id) {
      if (!confirm('确认拒绝该工单？将退回至待提交状态。')) return
      await rejectOrder(id)
      this.loadData()
    }
  }
}
</script>

<style scoped>
.page-container { padding: 24px; max-width: 1300px; margin: 0 auto; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 22px; color: #1a1a2e; }
.btn-create { padding: 8px 20px; background: #FA541C; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-size: 14px; }
.btn-create:hover { background: #D4380D; }

.filter-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.filter-bar input, .filter-bar select { height: 36px; padding: 0 10px; border: 1px solid #d9d9d9; border-radius: 6px; font-size: 13px; outline: none; }
.filter-bar input[type="date"] { width: 150px; }
.btn-search { padding: 0 18px; height: 36px; background: #FA541C; color: #fff; border: none; border-radius: 6px; cursor: pointer; }
.btn-reset { padding: 0 18px; height: 36px; background: #fff; border: 1px solid #d9d9d9; border-radius: 6px; cursor: pointer; }

.table-wrapper { background: #fff; border-radius: 10px; padding: 20px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
table { width: 100%; border-collapse: collapse; }
th, td { padding: 12px 14px; border-bottom: 1px solid #f0f0f0; font-size: 13px; text-align: left; }
th { color: #8c8c8c; font-weight: 500; }
.order-no { font-weight: 600; color: #1a1a2e; }
.actions { display: flex; gap: 6px; flex-wrap: wrap; }
.actions button { padding: 3px 10px; border: 1px solid #d9d9d9; background: #fff; border-radius: 4px; cursor: pointer; font-size: 12px; color: #666; }
.actions button:hover { border-color: #1890ff; color: #1890ff; }
.actions .btn-submit:hover { border-color: #52c41a; color: #52c41a; }
.actions .btn-confirm:hover { border-color: #52c41a; color: #52c41a; }
.actions .btn-reject:hover { border-color: #ff4d4f; color: #ff4d4f; }

.tag-pending { color: #faad14; background: #fffbe6; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.tag-confirming { color: #1890ff; background: #e6f7ff; padding: 2px 10px; border-radius: 10px; font-size: 12px; }
.tag-done { color: #52c41a; background: #f6ffed; padding: 2px 10px; border-radius: 10px; font-size: 12px; }

.empty { text-align: center; color: #999; padding: 40px; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 14px; margin-top: 16px; font-size: 13px; }
.pagination button { padding: 6px 16px; border: 1px solid #d9d9d9; background: #fff; border-radius: 4px; cursor: pointer; }
.pagination button:disabled { cursor: not-allowed; opacity: 0.5; }
</style>
