<template>
  <div class="timesheets-page">
    <PageHeader title="📋 Табели" />

    <div class="report-list">
      <DataTable :value="reports" stripedRows class="p-datatable-sm">
        <Column field="name" header="Название отчёта" sortable />
        <Column field="description" header="Описание" />
        <Column header="Действия" style="width:120px">
          <template #body="{ data }">
            <Button
              label="Выбрать"
              icon="pi pi-chevron-right"
              class="p-button-sm"
              @click="openReportDialog(data)"
            />
          </template>
        </Column>
      </DataTable>
    </div>

    <!-- Диалог параметров отчёта -->
    <Dialog
      v-model:visible="dialogVisible"
      :header="'Параметры отчёта: ' + selectedReport?.name"
      :modal="true"
      :style="{ width: '500px' }"
    >
      <div v-if="selectedReport" class="dialog-body">
        <div
          v-for="field in selectedReport.fields"
          :key="field.name"
          class="field"
        >
          <label :for="field.name">
            {{ field.label }}
            <span v-if="field.required" class="required">*</span>
          </label>

          <!-- Текстовое поле -->
          <InputText
            v-if="field.type === 'text'"
            :id="field.name"
            v-model="reportParams[field.name]"
            class="w-full"
          />

          <!-- Выпадающий список -->
          <Dropdown
            v-else-if="field.type === 'select'"
            :id="field.name"
            v-model="reportParams[field.name]"
            :options="field.options || []"
            placeholder="Выберите сотрудника"
            class="w-full"
          />

          <!-- Поле даты -->
          <Calendar
            v-else-if="field.type === 'date'"
            :id="field.name"
            v-model="reportParams[field.name]"
            dateFormat="dd.mm.yy"
            class="w-full"
            showIcon
            appendTo="body"
          />
        </div>
      </div>

      <template #footer>
        <Button label="Отмена" icon="pi pi-times" @click="dialogVisible=false" class="p-button-text" />
        <Button label="Сформировать" icon="pi pi-file" @click="generateReport" />
      </template>
    </Dialog>

    <!-- Диалог результатов -->
    <Dialog
      v-model:visible="showResultDialog"
      header="Результаты отчёта"
      :modal="true"
      :style="{ width: '80%', maxWidth: '1200px' }"
    >
      <!-- Отчёт "Посещаемость сотрудника" -->
      <DataTable
        v-if="selectedReport?.id === 'attendance' && reportResult && reportResult.length"
        :value="reportResult"
        stripedRows
        class="p-datatable-sm"
      >
        <Column field="date" header="Дата" sortable>
          <template #body="{ data }">
            {{ new Date(data.date).toLocaleDateString('ru-RU') }}
          </template>
        </Column>
        <Column field="shiftId" header="Смена" sortable />
        <Column field="employeeName" header="Сотрудник" sortable />
        <Column field="firstEntry" header="Первый вход" sortable>
          <template #body="{ data }">
            {{ data.firstEntry ? data.firstEntry.substring(0,5) : '-' }}
          </template>
        </Column>
        <Column field="lastExit" header="Последний выход" sortable>
          <template #body="{ data }">
            {{ data.lastExit ? data.lastExit.substring(0,5) : '-' }}
          </template>
        </Column>
        <Column field="totalCheckpoints" header="Чекпоинтов за смену" sortable />
        <Column field="plannedCheckpoints" header="План" sortable />
        <Column header="Выполнение" sortable>
          <template #body="{ data }">
            <i
              v-if="data.totalCheckpoints === data.plannedCheckpoints"
              class="pi pi-check-circle text-green"
              style="font-size: 1.2rem;"
            />
            <i
              v-else
              class="pi pi-times-circle text-red"
              style="font-size: 1.2rem;"
            />
          </template>
        </Column>
      </DataTable>

      <!-- Отчёт "Инциденты по сменам" -->
      <DataTable
        v-if="selectedReport?.id === 'shift-incidents' && reportResult && reportResult.length"
        :value="reportResult"
        stripedRows
        class="p-datatable-sm"
      >
        <Column field="shiftId" header="Смена" sortable />
        <Column field="employeeName" header="Охранник" sortable />
        <Column field="shiftStart" header="Начало смены" sortable>
          <template #body="{ data }">
            {{ data.shiftStart ? new Date(data.shiftStart).toLocaleString('ru-RU') : '-' }}
          </template>
        </Column>
        <Column field="shiftEnd" header="Конец смены" sortable>
          <template #body="{ data }">
            {{ data.shiftEnd ? new Date(data.shiftEnd).toLocaleString('ru-RU') : '-' }}
          </template>
        </Column>
        <Column field="incidentCount" header="Кол-во инцидентов" sortable />
        <Column header="Инциденты">
          <template #body="{ data }">
            <div
              v-for="incident in data.incidents"
              :key="incident.id"
              class="incident-item"
            >
              <span class="incident-time">
                {{ new Date(incident.timestamp).toLocaleTimeString('ru-RU') }}
              </span>
              <span class="incident-type">
                {{ incident.incidentType }}
              </span>
              <span class="incident-desc">
                {{ incident.description }}
              </span>
            </div>
            <div v-if="!data.incidents || data.incidents.length === 0" class="no-incidents">
              Нет инцидентов
            </div>
          </template>
        </Column>
      </DataTable>

      <!-- Если данные не найдены -->
      <div v-if="!reportResult || reportResult.length === 0" class="no-data">
        Данные не найдены
      </div>

      <template #footer>
        <Button label="Закрыть" icon="pi pi-times" @click="showResultDialog=false" />
        <Button label="Экспорт CSV" icon="pi pi-download" @click="exportCSV" />
      </template>
    </Dialog>

    <Toast position="top-right" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useToast } from 'primevue/usetoast'
import http from '@/api/http'
import PageHeader from '@/components/PageHeader.vue'
import Dropdown from 'primevue/dropdown'

const toast = useToast()

// Список доступных отчётов
const reports = ref([])
const dialogVisible = ref(false)
const selectedReport = ref(null)
const reportParams = ref({})

// Результаты отчёта
const reportResult = ref(null)
const showResultDialog = ref(false)

// Список фамилий сотрудников
const guardNames = ref([])

// Загрузка списка отчётов
const loadReports = async () => {
  try {
    const response = await http.get('/timesheets/reports')
    console.log('Reports loaded:', response.data)
    reports.value = response.data
  } catch (error) {
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить список отчётов', life: 3000 })
  }
}

// Открыть диалог параметров
const openReportDialog = async (report) => {
  selectedReport.value = report

  // Загружаем фамилии для отчётов, где нужен выбор охранника
  if (report.id === 'attendance' || report.id === 'shift-incidents') {
    try {
      const response = await http.get('/reports/filters')
      guardNames.value = response.data.guardNames || []

      const options = ['все', ...guardNames.value]

      const employeeField = report.fields.find(f => f.name === 'employeeName')
      if (employeeField) {
        employeeField.type = 'select'
        employeeField.options = options
      }
    } catch (error) {
      toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить список сотрудников', life: 3000 })
    }
  }

  // Создаём параметры со значениями по умолчанию для дат
  const now = new Date()
  const monthAgo = new Date()
  monthAgo.setDate(monthAgo.getDate() - 30)

  const params = {}
  report.fields.forEach(f => {
    if (f.type === 'date') {
      params[f.name] = f.name === 'dateFrom' ? monthAgo : now
    } else {
      params[f.name] = ''
    }
  })
  reportParams.value = params
  dialogVisible.value = true
}

// Генерация отчёта
const generateReport = async () => {
console.log('=== GENERATE REPORT CALLED ===')
  console.log('Selected report:', selectedReport.value?.id)
  console.log('Params:', reportParams.value)
  // Валидация обязательных полей
  const missing = selectedReport.value.fields
    .filter(f => f.required && !reportParams.value[f.name])
    .map(f => f.label)
  if (missing.length > 0) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Заполните обязательные поля: ' + missing.join(', '), life: 3000 })
    return
  }

  // Отчёт "Посещаемость сотрудника"
  if (selectedReport.value.id === 'attendance') {
    const payload = {
      employeeName: reportParams.value.employeeName,
      dateFrom: reportParams.value.dateFrom ? reportParams.value.dateFrom.toISOString().split('T')[0] : null,
      dateTo: reportParams.value.dateTo ? reportParams.value.dateTo.toISOString().split('T')[0] : null
    }

    try {
      const response = await http.post('/timesheets/attendance', payload)
      reportResult.value = response.data
      dialogVisible.value = false
      showResultDialog.value = true
    } catch (error) {
      toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось сформировать отчёт', life: 3000 })
    }
    return
  }

  // Отчёт "Инциденты по сменам"
  if (selectedReport.value.id === 'shift-incidents') {
   console.log('=== SHIFT INCIDENTS REPORT ===')
    console.log('Payload:', payload)

    const payload = {
      employeeName: reportParams.value.employeeName,
      dateFrom: reportParams.value.dateFrom ? reportParams.value.dateFrom.toISOString().split('T')[0] : null,
      dateTo: reportParams.value.dateTo ? reportParams.value.dateTo.toISOString().split('T')[0] : null
    }

    try {
      const response = await http.post('/timesheets/shift-incidents', payload)
      console.log('Incident report data:', response.data) // ← логирование в консоль
      console.log('Incident report data:', JSON.stringify(response.data, null, 2))
      console.log('Response data:', response.data)
      reportResult.value = response.data
      dialogVisible.value = false
      showResultDialog.value = true
    } catch (err) {
     console.error('Error in shift-incidents:', error)
      console.error('Error loading shift-incidents:', error)
      toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось сформировать отчёт по инцидентам', life: 3000 })
    }
    return
  }
}

// Экспорт в CSV
const exportCSV = () => {
  if (!reportResult.value || reportResult.value.length === 0) {
    toast.add({ severity: 'warn', summary: 'Нет данных', detail: 'Нечего экспортировать', life: 3000 })
    return
  }

  const delimiter = ';'

  const escape = (str) => {
    if (str == null) return ''
    const s = String(str)
    if (s.includes(delimiter) || s.includes('"') || s.includes('\n')) {
      return '"' + s.replace(/"/g, '""') + '"'
    }
    return s
  }

  // Для отчёта "Инциденты по сменам" пока отдельный CSV
  if (selectedReport.value.id === 'shift-incidents') {
    const headers = ['Смена', 'Охранник', 'Начало смены', 'Конец смены', 'Кол-во инцидентов']
    const rows = reportResult.value.map(r => [
      r.shiftId || '',
      r.employeeName || '',
      r.shiftStart || '',
      r.shiftEnd || '',
      r.incidentCount || 0
    ].map(escape))

    const csvContent = [
      headers.map(escape).join(delimiter),
      ...rows.map(row => row.join(delimiter))
    ].join('\n')

    const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = 'incidents_report.csv'
    link.click()
    return
  }

  // Для отчёта "Посещаемость"
  const headers = ['Дата', 'Смена', 'Сотрудник', 'Первый вход', 'Последний выход', 'Чекпоинтов за смену', 'План', 'Выполнение']
  const rows = reportResult.value.map(r => [
    r.date,
    r.shiftId || '',
    r.employeeName,
    r.firstEntry || '',
    r.lastExit || '',
    r.totalCheckpoints,
    r.plannedCheckpoints || 0,
    r.totalCheckpoints === r.plannedCheckpoints ? '✓' : '✗'
  ].map(escape))

  const csvContent = [
    headers.map(escape).join(delimiter),
    ...rows.map(row => row.join(delimiter))
  ].join('\n')

  const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = 'attendance_report.csv'
  link.click()
}

onMounted(loadReports)
</script>

<style scoped>
.timesheets-page {
  padding: 20px;
}

.report-list {
  background: var(--surface-card);
  padding: 15px;
  border-radius: 6px;
  border: 1px solid var(--surface-border);
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.field {
  display: flex;
  flex-direction: column;
}
.field label {
  font-weight: 500;
  margin-bottom: 4px;
}
.required {
  color: red;
}
.w-full {
  width: 100%;
}

.incident-item {
  border-bottom: 1px solid #f0f0f0;
  padding: 6px 0;
}
.incident-item:last-child {
  border-bottom: none;
}
.incident-time {
  font-weight: 600;
  margin-right: 10px;
  color: #333;
}
.incident-type {
  color: #007bff;
  margin-right: 10px;
  font-size: 0.9rem;
}
.incident-desc {
  color: #555;
  font-size: 0.9rem;
}
.no-incidents {
  color: #999;
  padding: 4px 0;
}
.no-data {
  text-align: center;
  padding: 20px;
  color: #999;
}
</style>