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
      <DataTable :value="reportResult" stripedRows class="p-datatable-sm" v-if="reportResult && reportResult.length">
        <Column field="date" header="Дата" sortable>
          <template #body="{ data }">
            {{ new Date(data.date).toLocaleDateString('ru-RU') }}
          </template>
        </Column>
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
        <Column field="totalCheckpoints" header="Кол-во отметок" sortable />
        <Column header="Точки">
          <template #body="{ data }">
            {{ data.checkpointNames ? data.checkpointNames.join(', ') : '' }}
          </template>
        </Column>
      </DataTable>
      <div v-else style="text-align:center; padding:20px; color:#999;">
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
    reports.value = response.data
  } catch (error) {
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить список отчётов', life: 3000 })
  }
}

// Открыть диалог параметров
const openReportDialog = async (report) => {
  selectedReport.value = report

  // Если отчёт "Посещаемость" – загружаем фамилии и преобразуем поле
  if (report.id === 'attendance') {
    try {
      const response = await http.get('/reports/filters')
      guardNames.value = response.data.guardNames || []
      const employeeField = report.fields.find(f => f.name === 'employeeName')
      if (employeeField) {
        employeeField.type = 'select'
        employeeField.options = guardNames.value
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
      params[f.name] = f.name === 'dateFrom' ? new Date(monthAgo) : new Date(now)
     } else {
      params[f.name] = ''
    }
  })
  reportParams.value = params
  dialogVisible.value = true
}

// Генерация отчёта
const generateReport = async () => {
  // Валидация обязательных полей
    const missing = selectedReport.value.fields
      .filter(f => f.required && !reportParams.value[f.name])
      .map(f => f.label)
    if (missing.length > 0) {
      toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Заполните обязательные поля: ' + missing.join(', '), life: 3000 })
      return
    }

  // Подготавливаем параметры: даты в формате YYYY-MM-DD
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
  }

// Экспорт в CSV
const exportCSV = () => {
  if (!reportResult.value || reportResult.value.length === 0) {
    toast.add({ severity: 'warn', summary: 'Нет данных', detail: 'Нечего экспортировать', life: 3000 })
    return
  }

  const delimiter = ';' // ← разделитель столбцов для Excel (русская локаль)

  // Экранирование полей: если внутри есть разделитель, кавычки или перенос строки – оборачиваем в кавычки
  const escape = (str) => {
    if (str == null) return ''
    const s = String(str)
    if (s.includes(delimiter) || s.includes('"') || s.includes('\n')) {
      return '"' + s.replace(/"/g, '""') + '"'
    }
    return s
  }

  const headers = ['Дата', 'Сотрудник', 'Первый вход', 'Последний выход', 'Кол-во отметок', 'Точки']
  const rows = reportResult.value.map(r => [
    r.date,
    r.employeeName,
    r.firstEntry || '',
    r.lastExit || '',
    r.totalCheckpoints,
    r.checkpointNames ? r.checkpointNames.join(', ') : '' // внутри точек используем запятую с пробелом (не конфликтует с разделителем)
  ].map(escape))

  // Собираем CSV: заголовки + строки, разделяем переносами строк
  const csvContent = [
    headers.map(escape).join(delimiter),
    ...rows.map(row => row.join(delimiter))
  ].join('\n')

  // Добавляем BOM для корректного отображения кириллицы в Excel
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
</style>