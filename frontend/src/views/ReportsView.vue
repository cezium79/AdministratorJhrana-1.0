<template>
  <div>
    <div class="header">
      <h1>🛡️ Контроль обходов</h1>
      <div class="header-actions">
        <span>Администратор</span>
        <button class="btn btn-cloud btn-small" @click="checkCloud" :disabled="cloudCheckLoading">
          {{ cloudCheckLoading ? 'Проверка...' : '☁️ Проверить облако' }}
        </button>
        <button class="btn btn-warning btn-small" @click="checkEmails" :disabled="emailCheckLoading">
          {{ emailCheckLoading ? 'Проверка...' : '📧 Проверить почту' }}
        </button>
        <button class="btn btn-secondary btn-small" @click="handleLogout">Выйти</button>
      </div>
    </div>
    <div class="container">
      <!-- Email Check Result -->
      <div v-if="emailCheckMessage" :class="'email-check-result ' + emailCheckMessageType">
        {{ emailCheckMessage }}
      </div>
      <!-- Filters -->
      <div class="filters">
        <div class="form-group">
          <label>Охранник</label>
          <select v-model="filters.guardName" class="input" style="width: 100%">
            <option value="">Все охранники</option>
            <option v-for="name in guardNames" :key="name" :value="name">{{ name }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>Поиск</label>
          <input
            type="text"
            v-model="filters.title"
            placeholder="Поиск по названию"
            class="input"
          />
        </div>
        <div class="form-group">
          <label>Дата с</label>
          <input
            type="date"
            v-model="filters.dateFrom"
            class="input"
          />
        </div>
        <div class="form-group">
          <label>Дата по</label>
          <input
            type="date"
            v-model="filters.dateTo"
            class="input"
          />
        </div>
        <div class="form-group" style="display: flex; align-items: flex-end">
          <button class="btn btn-primary" @click="loadReports">Применить</button>
        </div>
      </div>

      <!-- Reports Table -->
      <div class="table-container">
        <div v-if="loading" class="loading">
          <div class="spinner"></div>
        </div>
        <table v-else>
          <thead>
            <tr>
              <th @click="changeSort('id')">№ ↕</th>
              <th @click="changeSort('uploadedAt')">Дата и время ↕</th>
              <th @click="changeSort('guardName')">Охранник ↕</th>
              <th @click="changeSort('title')">Название ↕</th>
              <th>Тип</th>
              <th>Размер</th>
              <th>Действия</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="reports.length === 0">
              <td colspan="7" style="text-align: center; padding: 40px; color: #999;">
                Отчёты не найдены
              </td>
            </tr>
            <tr v-for="report in reports" :key="report.id" @click="openReport(report)">
              <td>{{ report.id }}</td>
              <td>{{ formatDate(report.uploadedAt) }}</td>
              <td>{{ report.guardName || '—' }}</td>
              <td>{{ report.title || '—' }}</td>
              <td><ReportTypeBadge :report="report" /></td>
              <td>{{ formatSize(report.size) }}</td>
              <td @click.stop>
                <button class="btn btn-primary btn-small" @click="previewReport(report)" title="Просмотр">👁</button>
                <button class="btn btn-success btn-small" @click="downloadReport(report)" title="Скачать">⬇</button>
                <button class="btn btn-secondary btn-small" @click="printReport(report)" title="Печать">🖨</button>
                <button class="btn btn-danger btn-small" @click="deleteReport(report)" title="Удалить">❌</button>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- Pagination -->
        <div class="pagination" v-if="totalPages > 1">
          <button
            class="btn btn-secondary btn-small"
            :disabled="currentPage === 0"
            @click="goToPage(currentPage - 1)"
          >
            ← Назад
          </button>
          <span class="pagination-info">
            Страница {{ currentPage + 1 }} из {{ totalPages }} (всего {{ totalElements }})
          </span>
          <button
            class="btn btn-secondary btn-small"
            :disabled="currentPage >= totalPages - 1"
            @click="goToPage(currentPage + 1)"
          >
            Вперёд →
          </button>
        </div>
      </div>
    </div>

    <!-- Report Preview Modal -->
    <ReportPreviewModal
      v-if="selectedReport"
      :report="selectedReport"
      @close="selectedReport = null"
      @delete="(id) => handleDelete(id)"
      @openEmail="(id) => openEmailModal(id)"
    />

    <!-- Send Email Modal -->
    <div v-if="showEmailModal" class="modal-overlay" @click.self="showEmailModal = false">
      <div class="modal" style="max-width: 400px;">
        <div class="modal-header">
          <h2>Отправить на email</h2>
          <button class="modal-close" @click="showEmailModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>Адрес email</label>
            <input type="email" v-model="emailAddress" placeholder="email@example.com" />
          </div>
          <div v-if="emailError" class="error-message">{{ emailError }}</div>
          <div v-if="emailSuccess" class="success-message">{{ emailSuccess }}</div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showEmailModal = false">Отмена</button>
          <button class="btn btn-primary" @click="sendEmail" :disabled="emailSending">
            {{ emailSending ? 'Отправка...' : 'Отправить' }}
          </button>
        </div>
      </div>
    </div>
  </div>
  <!-- Боковая панель с кнопками -->
  <div class="side-panel">
    <button class="btn btn-settings btn-side" @click="goToSettings">
      ⚙️ Настройки
    </button>
    <button class="btn btn-settings btn-side" @click="goToTimesheets">
      📋     Табели
    </button>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'  // ← импортируем useRouter
import http from '../api/http'
import ReportTypeBadge from '../components/ReportTypeBadge.vue'
import ReportPreviewModal from '../components/ReportPreviewModal.vue'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'ReportsView',
  components: {
    ReportTypeBadge,
    ReportPreviewModal
  },
  setup() {
    const router = useRouter()  // ← получаем экземпляр роутера
const cloudCheckLoading = ref(false)
const cloudCheckMessage = ref('')
const cloudCheckMessageType = ref('')
    const reports = ref([])
    const loading = ref(false)
    const currentPage = ref(0)
    const pageSize = ref(20)
    const totalElements = ref(0)
    const totalPages = ref(0)
    const guardNames = ref([])
    const selectedReport = ref(null)
    const sortField = ref('uploadedAt')
    const sortDirection = ref('DESC')
    const showEmailModal = ref(false)
    const emailReportId = ref(null)
    const emailAddress = ref('')
    const emailError = ref('')
    const emailSuccess = ref('')
    const emailSending = ref(false)
    const emailCheckLoading = ref(false)
    const emailCheckMessage = ref('')
    const emailCheckMessageType = ref('')
    const authStore = useAuthStore()

    const checkCloud = async () => {
      cloudCheckLoading.value = true
      cloudCheckMessage.value = ''
      cloudCheckMessageType.value = ''

      try {
        const response = await http.post('/reports/process-s3', {})
        cloudCheckMessage.value = response.data.status === 'success'
          ? '✅ Проверка облака запущена'
          : '❌ ' + response.data.message
        cloudCheckMessageType.value = response.data.status === 'success'
          ? 'success'
          : 'error'
      } catch (error) {
        cloudCheckMessage.value = '❌ Ошибка подключения к серверу'
        cloudCheckMessageType.value = 'error'
        console.error('Cloud check error:', error)
      } finally {
        cloudCheckLoading.value = false
      }
    }

    const filters = ref({
      guardName: '',
      title: '',
      dateFrom: '',
      dateTo: ''
    })

    const formatDate = (dateStr) => {
      if (!dateStr) return '—'
      const d = new Date(dateStr)
      return d.toLocaleString('ru-RU', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    const formatSize = (size) => {
      if (!size) return '—'
      if (size < 1024) return size + ' Б'
      if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' КБ'
      return (size / (1024 * 1024)).toFixed(1) + ' МБ'
    }

    const loadReports = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          size: pageSize.value,
          sortBy: sortField.value,
          direction: sortDirection.value
        }

        if (filters.value.guardName) {
          params.guardName = filters.value.guardName
        }
        if (filters.value.title) {
          params.title = filters.value.title
        }
        if (filters.value.dateFrom) {
          params.dateFrom = new Date(filters.value.dateFrom).toISOString()
        }
        if (filters.value.dateTo) {
          params.dateTo = new Date(filters.value.dateTo + 'T23:59:59').toISOString()
        }

        const response = await http.get('/reports', { params })
        reports.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        totalPages.value = response.data.totalPages || 0
      } catch (error) {
        console.error('Error loading reports:', error)
      } finally {
        loading.value = false
      }
    }

    const loadGuardNames = async () => {
      try {
        const response = await http.get('/reports/filters')
        guardNames.value = response.data.guardNames || []
      } catch (e) {
        // ignore
      }
    }

    const changeSort = (field) => {
      if (sortField.value === field) {
        sortDirection.value = sortDirection.value === 'ASC' ? 'DESC' : 'ASC'
      } else {
        sortField.value = field
        sortDirection.value = 'DESC'
      }
      loadReports()
    }

    const goToPage = (page) => {
      currentPage.value = page
      loadReports()
    }

    const openReport = (report) => {
      selectedReport.value = report
    }

    const previewReport = (report) => {
      selectedReport.value = report
    }

    const downloadReport = async (report) => {
      try {
        const response = await http.get(`/reports/${report.id}/download`, {
          responseType: 'blob'
        })
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', report.filePath || `report_${report.id}.pdf`)
        document.body.appendChild(link)
        link.click()
        link.remove()
        window.URL.revokeObjectURL(url)
      } catch (error) {
        console.error('Download error:', error)
      }
    }

   const printReport = (report) => {
     if (report.htmlUrl) {
       window.open(`/api/reports/${report.id}/html`, '_blank')
     } else if (report.pdfUrl) {
       window.open(`/api/reports/${report.id}/pdf`, '_blank')
     }
   }

    const deleteReport = async (report) => {
      if (!confirm(`Удалить отчёт "${report.title}"?`)) return
      try {
        await http.delete(`/reports/${report.id}`)
        await loadReports()
      } catch (error) {
        console.error('Delete error:', error)
      }
    }

    const handleDelete = async (id) => {
      await loadReports()
      selectedReport.value = null
    }

   const handleLogout = () => {
     authStore.logout()
     router.push('/login')
   }

    const openEmailModal = (reportId) => {
      emailReportId.value = reportId
      emailAddress.value = ''
      emailError.value = ''
      emailSuccess.value = ''
      showEmailModal.value = true
    }

    const sendEmail = async () => {
      if (!emailAddress.value) {
        emailError.value = 'Введите адрес email'
        return
      }
      emailSending.value = true
      emailError.value = ''
      emailSuccess.value = ''
      try {
        await http.post(`/reports/${emailReportId.value}/email`, {
          email: emailAddress.value
        })
        emailSuccess.value = 'Отчёт успешно отправлен!'
        setTimeout(() => {
          showEmailModal.value = false
        }, 1500)
      } catch (error) {
        emailError.value = 'Ошибка при отправке'
      } finally {
        emailSending.value = false
      }
    }

    const checkEmails = async () => {
      emailCheckLoading.value = true
      emailCheckMessage.value = ''
      emailCheckMessageType.value = ''

      try {
        const response = await http.post('/reports/check-email', {})
        emailCheckMessage.value = response.data.status === 'success'
          ? `✅ Принято писем: ${response.data.processedCount}`
          : `❌ ${response.data.message}`
        emailCheckMessageType.value = response.data.status === 'success'
          ? 'success'
          : 'error'

        if (response.data.status === 'success') {
          await loadReports()
        }
      } catch (error) {
        emailCheckMessage.value = '❌ Ошибка подключения к серверу'
        emailCheckMessageType.value = 'error'
        console.error('Email check error:', error)
      } finally {
        emailCheckLoading.value = false
      }
    }
const goToTimesheets = () => {
  router.push('/timesheets')
}
    // Новая функция перехода в настройки
    const goToSettings = () => {
      router.push('/settings')
    }

    onMounted(() => {
      loadReports()
      loadGuardNames()
    })

    return {
      reports,
      loading,
      currentPage,
      totalElements,
      totalPages,
      guardNames,
      selectedReport,
      filters,
      showEmailModal,
      emailAddress,
      emailError,
      emailSuccess,
      emailSending,
      formatDate,
      formatSize,
      loadReports,
      changeSort,
      goToPage,
      openReport,
      previewReport,
      downloadReport,
      printReport,
      deleteReport,
      handleDelete,
      handleLogout,
      openEmailModal,
      sendEmail,
      emailCheckLoading,
      emailCheckMessage,
      emailCheckMessageType,
      checkEmails,
      goToSettings,  // ← возвращаем новую функцию
      goToTimesheets,  // ← добавьте эту строку
      cloudCheckLoading,
        cloudCheckMessage,
        cloudCheckMessageType,
        checkCloud
    }
  }
}
</script>

<style scoped>
/* Боковая панель */
.side-panel {
  position: fixed;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 10px;
  z-index: 100;
}

.btn-side {
  padding: 12px 18px;
  font-size: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  width: 140px;
  text-align: center;
}

.btn-settings {
  background-color: #6c757d;
  color: #fff;
  border: none;
  cursor: pointer;
  transition: background 0.2s;
}
.btn-settings:hover {
  background-color: #5a6268;
}
/* Добавляем стиль для кнопки настроек */
.btn-settings {
  background-color: #6c757d;
  color: #fff;
  border-color: #6c757d;
}
.btn-settings:hover {
  background-color: #5a6268;
  border-color: #545b62;
}

.email-check-result {
  padding: 12px 16px;
  margin: 10px 0 20px 0;
  border-radius: 4px;
  font-weight: 500;
  text-align: center;
}
.email-check-result.success {
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}
.email-check-result.error {
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}
.btn-warning {
  background-color: #ffc107;
  color: #000;
  border-color: #ffc107;
}
.btn-warning:hover {
  background-color: #e0a800;
  border-color: #d39e00;
}
.btn-warning:disabled {
  background-color: #ffe69c;
  border-color: #ffe69c;
  color: #666;
  cursor: not-allowed;
}
.btn-cloud {
  background-color: #17a2b8;
  color: #fff;
  border-color: #17a2b8;
}
.btn-cloud:hover {
  background-color: #138496;
  border-color: #117a8b;
}
.btn-cloud:disabled {
  background-color: #9cd3d9;
  border-color: #9cd3d9;
  color: #666;
  cursor: not-allowed;
}
</style>