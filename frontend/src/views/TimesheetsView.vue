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

          <!-- Поле даты -->
          <Calendar
            v-else-if="field.type === 'date'"
            :id="field.name"
            v-model="reportParams[field.name]"
            dateFormat="dd.mm.yy"
            class="w-full"
            showIcon
          />

          <!-- Другие типы полей можно добавить позже -->
        </div>
      </div>

      <template #footer>
        <Button label="Отмена" icon="pi pi-times" @click="dialogVisible=false" class="p-button-text" />
        <Button label="Сформировать" icon="pi pi-file" @click="generateReport" />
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

const toast = useToast()

const reports = ref([])
const dialogVisible = ref(false)
const selectedReport = ref(null)
const reportParams = ref({})

const loadReports = async () => {
  try {
    const response = await http.get('/timesheets/reports')
    reports.value = response.data
  } catch (error) {
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить список отчётов', life: 3000 })
  }
}

const openReportDialog = (report) => {
  selectedReport.value = report
  // Сбрасываем параметры: заполняем пустыми значениями
  const params = {}
  report.fields.forEach(f => {
    params[f.name] = f.type === 'date' ? null : ''
  })
  reportParams.value = params
  dialogVisible.value = true
}

const generateReport = () => {
  // Проверяем обязательные поля
  const missing = selectedReport.value.fields
    .filter(f => f.required && !reportParams.value[f.name])
    .map(f => f.label)
  if (missing.length > 0) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Заполните обязательные поля: ' + missing.join(', '), life: 3000 })
    return
  }

  // Здесь будет реальная генерация отчёта
  console.log('Параметры:', reportParams.value)
  toast.add({ severity: 'success', summary: 'Отчёт сформирован', detail: 'Данные будут отображены позже', life: 3000 })
  dialogVisible.value = false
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