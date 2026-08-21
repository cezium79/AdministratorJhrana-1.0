<template>
  <div class="settings-page">
    <div class="page-header">
      <h1 class="page-title">⚙️ Настройки приложения</h1>
      <Button
        label="📋 Отчеты"
        icon="pi pi-list"
        class="p-button-primary"
        @click="$router.push('/')"
      />
    </div>

    <!-- Блок выбора файла -->
    <div class="file-selector">
      <div class="file-selector-row">
        <label for="configFile" class="file-label">📂 Файл настроек:</label>
        <Dropdown
          id="configFile"
          v-model="selectedFile"
          :options="configFiles"
          placeholder="Выберите файл"
          :loading="loadingFiles"
          @change="loadSelectedConfig"
          style="width: 350px;"
          class="file-dropdown"
        />
        <Button
          label="Обновить список"
          icon="pi pi-refresh"
          @click="loadFileList"
          class="p-button-sm"
          :loading="loadingFiles"
        />
      </div>
      <div v-if="selectedFile" class="file-info">
        Текущий файл: <strong>{{ selectedFile }}</strong>
      </div>
    </div>

    <div v-if="!settings" class="loading">Загрузка...</div>

    <div v-else>
      <TabView v-model:activeIndex="activeTab">
        <!-- Вкладка: Сотрудники -->
        <TabPanel header="👥 Сотрудники">
          <div class="table-toolbar">
            <Button label="Добавить сотрудника" icon="pi pi-plus" @click="openAddEmployee" />
          </div>
          <DataTable :value="settings.employees" stripedRows class="p-datatable-sm">
            <Column field="name" header="Имя" sortable />
            <Column field="role" header="Роль" sortable />
            <Column field="nfcId" header="NFC ID" />
            <Column header="Действия" style="width:120px">
              <template #body="{ data, index }">
                <Button icon="pi pi-pencil" class="p-button-rounded p-button-text" @click="editEmployee(index)" />
                <Button icon="pi pi-trash" class="p-button-rounded p-button-danger p-button-text" @click="deleteEmployee(index)" />
              </template>
            </Column>
          </DataTable>

          <Dialog v-model:visible="employeeDialogVisible" header="Сотрудник" :modal="true" :style="{ width: '450px' }">
            <div class="field">
              <label>Имя <span class="required">*</span></label>
              <InputText v-model="editingEmployee.name" class="w-full" />
            </div>
            <div class="field">
              <label>Роль <span class="required">*</span></label>
              <Dropdown v-model="editingEmployee.role" :options="roleOptions" class="w-full" placeholder="Выберите роль" />
            </div>
            <div class="field">
              <label>NFC ID</label>
              <InputText v-model="editingEmployee.nfcId" class="w-full" />
            </div>
            <template #footer>
              <Button label="Отмена" icon="pi pi-times" @click="employeeDialogVisible=false" class="p-button-text" />
              <Button label="Сохранить" icon="pi pi-check" @click="saveEmployee" />
            </template>
          </Dialog>
        </TabPanel>

        <!-- Вкладка: Персонал (Staff) -->
        <TabPanel header="👔 Персонал">
          <div class="table-toolbar">
            <Button label="Добавить сотрудника" icon="pi pi-plus" @click="openAddStaff" />
          </div>
          <DataTable :value="settings.staff" stripedRows class="p-datatable-sm">
            <Column field="tabNumber" header="Табельный номер" sortable />
            <Column field="lastName" header="Фамилия" sortable />
            <Column field="firstName" header="Имя" sortable />
            <Column field="middleName" header="Отчество" sortable />
            <Column field="position" header="Должность" sortable />
            <Column header="Действия" style="width:120px">
              <template #body="{ data, index }">
                <Button icon="pi pi-pencil" class="p-button-rounded p-button-text" @click="editStaff(index)" />
                <Button icon="pi pi-trash" class="p-button-rounded p-button-danger p-button-text" @click="deleteStaff(index)" />
              </template>
            </Column>
          </DataTable>

          <Dialog v-model:visible="staffDialogVisible" header="Сотрудник (персонал)" :modal="true" :style="{ width: '500px' }">
            <div class="field">
              <label>Табельный номер <span class="required">*</span></label>
              <InputText v-model="editingStaff.tabNumber" class="w-full" />
            </div>
            <div class="field">
              <label>Фамилия <span class="required">*</span></label>
              <InputText v-model="editingStaff.lastName" class="w-full" />
            </div>
            <div class="field">
              <label>Имя <span class="required">*</span></label>
              <InputText v-model="editingStaff.firstName" class="w-full" />
            </div>
            <div class="field">
              <label>Отчество</label>
              <InputText v-model="editingStaff.middleName" class="w-full" />
            </div>
            <div class="field">
              <label>Должность <span class="required">*</span></label>
              <InputText v-model="editingStaff.position" class="w-full" />
            </div>
            <template #footer>
              <Button label="Отмена" icon="pi pi-times" @click="staffDialogVisible=false" class="p-button-text" />
              <Button label="Сохранить" icon="pi pi-check" @click="saveStaff" />
            </template>
          </Dialog>
        </TabPanel>

        <!-- Вкладка: Точки -->
        <TabPanel header="📍 Контрольные точки">
          <div class="table-toolbar">
            <Button label="Добавить точку" icon="pi pi-plus" @click="openAddCheckpoint" />
          </div>
          <DataTable :value="settings.checkpoints" stripedRows class="p-datatable-sm">
            <Column field="id" header="ID" sortable />
            <Column field="name" header="Название" sortable />
            <Column field="action" header="Действие" sortable />
            <Column field="text" header="Текст вопроса" />
            <Column field="title" header="Заголовок" />
            <Column field="nfcId" header="NFC ID" />
            <Column field="answers" header="Ответы">
              <template #body="{ data }">
                {{ data.answers ? data.answers.join(', ') : '' }}
              </template>
            </Column>
            <Column header="Действия" style="width:120px">
              <template #body="{ data, index }">
                <Button icon="pi pi-pencil" class="p-button-rounded p-button-text" @click="editCheckpoint(index)" />
                <Button icon="pi pi-trash" class="p-button-rounded p-button-danger p-button-text" @click="deleteCheckpoint(index)" />
              </template>
            </Column>
          </DataTable>

          <Dialog v-model:visible="checkpointDialogVisible" header="Контрольная точка" :modal="true" :style="{ width: '550px' }">
            <div class="field">
              <label>ID <span class="required">*</span></label>
              <InputText v-model="editingCheckpoint.id" class="w-full" />
            </div>
            <div class="field">
              <label>Название <span class="required">*</span></label>
              <InputText v-model="editingCheckpoint.name" class="w-full" />
            </div>
            <div class="field">
              <label>Действие <span class="required">*</span></label>
              <Dropdown v-model="editingCheckpoint.action" :options="actionOptions" class="w-full" placeholder="Выберите действие" />
            </div>
            <div class="field" v-if="editingCheckpoint.action === 'question'">
              <label>Текст вопроса</label>
              <InputText v-model="editingCheckpoint.text" class="w-full" />
            </div>
            <div class="field" v-if="editingCheckpoint.action === 'input'">
              <label>Заголовок</label>
              <InputText v-model="editingCheckpoint.title" class="w-full" />
            </div>
            <div class="field">
              <label>NFC ID (опционально)</label>
              <InputText v-model="editingCheckpoint.nfcId" class="w-full" />
            </div>
            <div class="field">
              <label>Ответы (через запятую)</label>
              <Textarea v-model="editingCheckpoint.answersString" class="w-full" rows="2" />
            </div>
            <template #footer>
              <Button label="Отмена" icon="pi pi-times" @click="checkpointDialogVisible=false" class="p-button-text" />
              <Button label="Сохранить" icon="pi pi-check" @click="saveCheckpoint" />
            </template>
          </Dialog>
        </TabPanel>

        <!-- Вкладка: Маршруты -->
        <TabPanel header="🗺️ Маршруты">
          <div class="table-toolbar">
            <Button label="Добавить маршрут" icon="pi pi-plus" @click="openAddRoute" />
          </div>
          <DataTable :value="settings.routes" stripedRows class="p-datatable-sm">
            <Column field="id" header="ID" sortable />
            <Column field="name" header="Название" sortable />
            <Column field="isActive" header="Активен">
              <template #body="{ data }">
                <i :class="data.isActive ? 'pi pi-check-circle text-green' : 'pi pi-times-circle text-red'" />
              </template>
            </Column>
            <Column field="checkpointIds" header="Точки">
              <template #body="{ data }">
                {{ data.checkpointIds ? data.checkpointIds.join(', ') : '' }}
              </template>
            </Column>
            <Column header="Действия" style="width:120px">
              <template #body="{ data, index }">
                <Button icon="pi pi-pencil" class="p-button-rounded p-button-text" @click="editRoute(index)" />
                <Button icon="pi pi-trash" class="p-button-rounded p-button-danger p-button-text" @click="deleteRoute(index)" />
              </template>
            </Column>
          </DataTable>

          <Dialog v-model:visible="routeDialogVisible" header="Маршрут" :modal="true" :style="{ width: '550px' }">
            <div class="field">
              <label>ID <span class="required">*</span></label>
              <InputText v-model="editingRoute.id" class="w-full" />
            </div>
            <div class="field">
              <label>Название <span class="required">*</span></label>
              <InputText v-model="editingRoute.name" class="w-full" />
            </div>
            <div class="field">
              <label>Активен</label>
              <Checkbox v-model="editingRoute.isActive" :binary="true" />
            </div>
            <div class="field">
              <label>Точки маршрута</label>
             <MultiSelect
               v-model="editingRoute.checkpointIds"
               :options="checkpointOptions"
               optionLabel="label"
               optionValue="value"
               class="w-full"
               placeholder="Выберите точки"
               display="chip"
             />
            </div>
            <template #footer>
              <Button label="Отмена" icon="pi pi-times" @click="routeDialogVisible=false" class="p-button-text" />
              <Button label="Сохранить" icon="pi pi-check" @click="saveRoute" />
            </template>
          </Dialog>
        </TabPanel>

        <!-- Вкладка: Будильники -->
       <TabPanel header="⏰ Обходы">
          <div class="table-toolbar">
            <Button label="Добавить будильник" icon="pi pi-plus" @click="openAddAlarm" />
          </div>
          <DataTable :value="settings.alarms" stripedRows class="p-datatable-sm">
            <Column field="time" header="Время" sortable />
            <Column field="enabled" header="Включен">
              <template #body="{ data }">
                <i :class="data.enabled ? 'pi pi-check-circle text-green' : 'pi pi-times-circle text-red'" />
              </template>
            </Column>
            <Column field="routeName" header="Маршрут" />
            <Column header="Действия" style="width:120px">
              <template #body="{ data, index }">
                <Button icon="pi pi-pencil" class="p-button-rounded p-button-text" @click="editAlarm(index)" />
                <Button icon="pi pi-trash" class="p-button-rounded p-button-danger p-button-text" @click="deleteAlarm(index)" />
              </template>
            </Column>
          </DataTable>

          <Dialog v-model:visible="alarmDialogVisible" header="Будильник" :modal="true" :style="{ width: '450px' }">
            <div class="field">
              <label>Время <span class="required">*</span></label>
              <InputText type="time" v-model="editingAlarm.time" class="w-full" />
            </div>
            <div class="field">
              <label>Включен</label>
              <Checkbox v-model="editingAlarm.enabled" :binary="true" />
            </div>
            <div class="field">
              <label>Маршрут <span class="required">*</span></label>
              <Dropdown
                v-model="editingAlarm.routeId"
                :options="routeOptions"
                optionLabel="label"
                optionValue="value"
                class="w-full"
                placeholder="Выберите маршрут"
                @change="onAlarmRouteChange"
              />
            </div>
            <template #footer>
              <Button label="Отмена" icon="pi pi-times" @click="alarmDialogVisible=false" class="p-button-text" />
              <Button label="Сохранить" icon="pi pi-check" @click="saveAlarm" />
            </template>
          </Dialog>
        </TabPanel>

        <!-- Вкладка: Общие настройки -->
        <TabPanel header="⚙️ Общие">
          <div class="grid">
            <div class="col-12">
              <h3>Параметры маршрутов</h3>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Количество обходов</label>
                <InputNumber v-model="settings.route_settings.rounds_count" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Допуск (мин)</label>
                <InputNumber v-model="settings.route_settings.tolerance" class="w-full" />
              </div>
            </div>
            <div class="col-12">
              <h3>Дополнительные списки</h3>
            </div>
            <div class="col-6">
              <div class="field">
                <label>route_checkpoints (через запятую)</label>
                <Textarea v-model="routeCheckpointsString" class="w-full" rows="3" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>route_times (через запятую)</label>
                <Textarea v-model="routeTimesString" class="w-full" rows="3" />
              </div>
            </div>
            <div class="col-12">
              <h3>Флаги</h3>
            </div>
            <div class="col-3">
              <div class="field-checkbox">
                <Checkbox v-model="settings.strict_sequence_enabled" :binary="true" />
                <label>Строгая последовательность</label>
              </div>
            </div>
            <div class="col-3">
              <div class="field-checkbox">
                <Checkbox v-model="settings.auto_end_round_enabled" :binary="true" />
                <label>Автозавершение обхода</label>
              </div>
            </div>
            <div class="col-3">
              <div class="field-checkbox">
                <Checkbox v-model="settings.sound_enabled" :binary="true" />
                <label>Звук</label>
              </div>
            </div>
            <div class="col-12">
              <h3>Звуковые события</h3>
            </div>
            <div class="col-3" v-for="i in 4" :key="i">
              <div class="field-checkbox">
                <Checkbox v-model="settings[`sound_event_${i}`]" :binary="true" />
                <label>Событие {{ i }}</label>
              </div>
            </div>
          </div>
        </TabPanel>

        <!-- Вкладка: SMTP / SMS / FileIO -->
        <TabPanel header="📧 Интеграции">
          <div class="grid">
            <div class="col-12">
              <h3>SMTP</h3>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Хост</label>
                <InputText v-model="settings.smtp_settings.host" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Порт</label>
                <InputNumber v-model="settings.smtp_settings.port" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Имя пользователя</label>
                <InputText v-model="settings.smtp_settings.username" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Пароль</label>
                <InputText v-model="settings.smtp_settings.password" type="password" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Получатель</label>
                <InputText v-model="settings.smtp_settings.recipient" class="w-full" />
              </div>
            </div>

            <div class="col-12">
              <h3>SMS</h3>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Телефон</label>
                <InputText v-model="settings.sms_settings.phone" class="w-full" />
              </div>
            </div>
            <div class="col-6">
              <div class="field">
                <label>Шаблон (используйте {url})</label>
                <InputText v-model="settings.sms_settings.template" class="w-full" />
              </div>
            </div>


          </div>
        </TabPanel>

        <!-- Вкладка: JSON редактор -->
        <TabPanel header="📄 JSON редактор">
          <div class="field">
            <label>Редактируйте JSON напрямую (будьте осторожны)</label>
            <Textarea v-model="jsonText" class="w-full" rows="20" style="font-family: monospace;" />
          </div>
        </TabPanel>
      </TabView>

      <!-- Кнопки управления внизу -->
      <div class="action-buttons">
        <Button label="Сохранить все" icon="pi pi-save" @click="saveAll" />
        <Button label="Отменить изменения" icon="pi pi-undo" @click="resetChanges" class="p-button-secondary" />
      </div>
    </div>

    <Toast position="top-right" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch, reactive, toRaw } from 'vue'
import { settingsApi } from '@/api/settings'
import { useToast } from 'primevue/usetoast'

const toast = useToast()

// Данные
const settings = ref(null)
const originalSettings = ref(null)
const activeTab = ref(0)

// Переменные для выбора файла
const configFiles = ref([])
const selectedFile = ref(null)
const loadingFiles = ref(false)

// Вспомогательные константы
const roleOptions = ['Старший смены', 'Охранник', 'Администратор']
const actionOptions = ['question', 'photo', 'checkpoint', 'input']

// --- Сотрудники ---
const employeeDialogVisible = ref(false)
const editingEmployee = reactive({ name: '', role: '', nfcId: '' })
let editingEmployeeIndex = -1

const openAddEmployee = () => {
  editingEmployeeIndex = -1
  Object.assign(editingEmployee, { name: '', role: '', nfcId: '' })
  employeeDialogVisible.value = true
}
const editEmployee = (index) => {
  editingEmployeeIndex = index
  Object.assign(editingEmployee, settings.value.employees[index])
  employeeDialogVisible.value = true
}
const saveEmployee = () => {
  if (!editingEmployee.name || !editingEmployee.role) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Имя и роль обязательны', life: 3000 })
    return
  }
  if (editingEmployeeIndex === -1) {
    settings.value.employees.push({ ...editingEmployee })
  } else {
    Object.assign(settings.value.employees[editingEmployeeIndex], editingEmployee)
  }
  employeeDialogVisible.value = false
}
const deleteEmployee = (index) => {
  if (confirm('Удалить сотрудника?')) {
    settings.value.employees.splice(index, 1)
  }
}
// --- Персонал (Staff) ---
const staffDialogVisible = ref(false)
const editingStaff = reactive({ id: '', tabNumber: '', lastName: '', firstName: '', middleName: '', position: '' })
let editingStaffIndex = -1

const openAddStaff = () => {
  editingStaffIndex = -1
  // генерируем новый UUID для нового сотрудника
  const newId = crypto.randomUUID ? crypto.randomUUID() : 'staff-' + Date.now()
  Object.assign(editingStaff, { id: newId, tabNumber: '', lastName: '', firstName: '', middleName: '', position: '' })
  staffDialogVisible.value = true
}

const editStaff = (index) => {
  editingStaffIndex = index
  Object.assign(editingStaff, settings.value.staff[index])
  staffDialogVisible.value = true
}

const saveStaff = () => {
  if (!editingStaff.tabNumber || !editingStaff.lastName || !editingStaff.firstName || !editingStaff.position) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Табельный номер, фамилия, имя и должность обязательны', life: 3000 })
    return
  }
  if (editingStaffIndex === -1) {
    settings.value.staff.push({ ...editingStaff })
  } else {
    Object.assign(settings.value.staff[editingStaffIndex], editingStaff)
  }
  staffDialogVisible.value = false
}

const deleteStaff = (index) => {
  if (confirm('Удалить сотрудника из персонала?')) {
    settings.value.staff.splice(index, 1)
  }
}

// --- Точки ---
const checkpointDialogVisible = ref(false)
const editingCheckpoint = reactive({ id: '', name: '', action: '', text: '', title: '', nfcId: '', answersString: '' })
let editingCheckpointIndex = -1

const openAddCheckpoint = () => {
  editingCheckpointIndex = -1
  Object.assign(editingCheckpoint, { id: '', name: '', action: '', text: '', title: '', nfcId: '', answersString: '' })
  checkpointDialogVisible.value = true
}
const editCheckpoint = (index) => {
  editingCheckpointIndex = index
  const cp = settings.value.checkpoints[index]
  Object.assign(editingCheckpoint, {
    ...cp,
    answersString: cp.answers ? cp.answers.join(', ') : ''
  })
  checkpointDialogVisible.value = true
}
const saveCheckpoint = () => {
  if (!editingCheckpoint.id || !editingCheckpoint.name || !editingCheckpoint.action) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'ID, название и действие обязательны', life: 3000 })
    return
  }
  const answers = editingCheckpoint.answersString
    ? editingCheckpoint.answersString.split(',').map(s => s.trim()).filter(s => s)
    : []
  const newCp = {
    id: editingCheckpoint.id,
    name: editingCheckpoint.name,
    action: editingCheckpoint.action,
    nfcId: editingCheckpoint.nfcId || undefined,
    answers
  }
  if (editingCheckpoint.action === 'question') {
    newCp.text = editingCheckpoint.text || ''
  } else if (editingCheckpoint.action === 'input') {
    newCp.title = editingCheckpoint.title || ''
  }
  if (editingCheckpointIndex === -1) {
    settings.value.checkpoints.push(newCp)
  } else {
    Object.assign(settings.value.checkpoints[editingCheckpointIndex], newCp)
  }
  checkpointDialogVisible.value = false
}
const deleteCheckpoint = (index) => {
  if (confirm('Удалить точку?')) {
    settings.value.checkpoints.splice(index, 1)
  }
}

// --- Маршруты ---
const routeDialogVisible = ref(false)
const editingRoute = reactive({ id: '', name: '', isActive: false, checkpointIds: [] })
let editingRouteIndex = -1

const checkpointOptions = computed(() => {
  return settings.value && typeof settings.value === 'object' ? settings.value.checkpoints.map(c => ({ label: `${c.id} - ${c.name}`, value: c.id })) : []
})
const openAddRoute = () => {
  editingRouteIndex = -1
  Object.assign(editingRoute, { id: '', name: '', isActive: false, checkpointIds: [] })
  routeDialogVisible.value = true
}
const editRoute = (index) => {
  editingRouteIndex = index
  Object.assign(editingRoute, settings.value.routes[index])
  routeDialogVisible.value = true
}
const saveRoute = () => {
  if (!editingRoute.id || !editingRoute.name) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'ID и название обязательны', life: 3000 })
    return
  }
  if (editingRouteIndex === -1) {
    settings.value.routes.push({ ...editingRoute })
  } else {
    Object.assign(settings.value.routes[editingRouteIndex], editingRoute)
  }
  routeDialogVisible.value = false
}
const deleteRoute = (index) => {
  if (confirm('Удалить маршрут?')) {
    settings.value.routes.splice(index, 1)
  }
}

// --- Будильники ---
const alarmDialogVisible = ref(false)
const editingAlarm = reactive({ id: 0, time: '', enabled: false, routeId: '', routeName: '' })
let editingAlarmIndex = -1
let nextAlarmId = 0

const routeOptions = computed(() => {
  if (settings.value && typeof settings.value === 'object' && Array.isArray(settings.value.routes)) {
    return settings.value.routes.map(r => ({ label: r.name, value: r.id }))
  }
  return []
})

const onAlarmRouteChange = () => {
  const route = settings.value.routes.find(r => r.id === editingAlarm.routeId)
  editingAlarm.routeName = route ? route.name : ''
}

const openAddAlarm = () => {
  if (!settings.value || !settings.value.routes || settings.value.routes.length === 0) {
    toast.add({ severity: 'warn', summary: 'Предупреждение', detail: 'Нет доступных маршрутов для выбора', life: 3000 })
    return
  }
  editingAlarmIndex = -1
  const maxId = settings.value.alarms.reduce((max, a) => Math.max(max, a.id), 0)
  nextAlarmId = maxId + 1
  Object.assign(editingAlarm, { id: nextAlarmId, time: '', enabled: false, routeId: '', routeName: '' })
  alarmDialogVisible.value = true
  console.log('Route options:', routeOptions.value)
  console.log('Settings routes:', settings.value?.routes)
}
const editAlarm = (index) => {
  if (!settings.value || !settings.value.routes || settings.value.routes.length === 0) {
    toast.add({ severity: 'warn', summary: 'Предупреждение', detail: 'Нет доступных маршрутов для выбора', life: 3000 })
    return
  }
  editingAlarmIndex = index
  Object.assign(editingAlarm, settings.value.alarms[index])
  alarmDialogVisible.value = true
  console.log('Route options:', routeOptions.value)
  console.log('Settings routes:', settings.value?.routes)
}
const saveAlarm = () => {
  if (!editingAlarm.time || !editingAlarm.routeId) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Время и маршрут обязательны', life: 3000 })
    return
  }
  if (editingAlarmIndex === -1) {
    settings.value.alarms.push({ ...editingAlarm })
  } else {
    Object.assign(settings.value.alarms[editingAlarmIndex], editingAlarm)
  }
  alarmDialogVisible.value = false
}
const deleteAlarm = (index) => {
  if (confirm('Удалить будильник?')) {
    settings.value.alarms.splice(index, 1)
  }
}

// --- Общие: строковые массивы ---
const routeCheckpointsString = ref('')
const routeTimesString = ref('')

// Синхронизация массивов с текстовыми полями
watch(routeCheckpointsString, (val) => {
  if (settings.value && typeof settings.value === 'object' && !Array.isArray(settings.value)) {
    settings.value.route_checkpoints = val.split(',').map(s => s.trim()).filter(s => s)
  }
}, { deep: true })

watch(routeTimesString, (val) => {
  if (settings.value && typeof settings.value === 'object' && !Array.isArray(settings.value)) {
    settings.value.route_times = val.split(',').map(s => s.trim()).filter(s => s)
  }
}, { deep: true })

const updateStringArrays = () => {
  if (settings.value && typeof settings.value === 'object' && !Array.isArray(settings.value)) {
    routeCheckpointsString.value = (settings.value.route_checkpoints || []).join(', ')
    routeTimesString.value = (settings.value.route_times || []).join(', ')
  }
}

// --- JSON редактор ---
const jsonText = ref('')
watch(jsonText, (val) => {
  if (settings.value && typeof settings.value === 'object' && !Array.isArray(settings.value)) {
    try {
      const parsed = JSON.parse(val)
      Object.assign(settings.value, parsed)
    } catch (e) {
      // игнорируем
    }
  }
}, { deep: true })

const updateJsonText = () => {
  if (settings.value && typeof settings.value === 'object' && !Array.isArray(settings.value)) {
    jsonText.value = JSON.stringify(settings.value, null, 2)
  }
}

// --- Методы для работы со списком файлов ---
const loadFileList = async () => {
  loadingFiles.value = true
  try {
    const response = await settingsApi.listConfigFiles()
    configFiles.value = response.data || []
    if (configFiles.value.length > 0) {
      const sorted = [...configFiles.value].sort().reverse()
      if (!selectedFile.value || !configFiles.value.includes(selectedFile.value)) {
        selectedFile.value = sorted[0]
      }
      await loadSelectedConfig()
    } else {
      toast.add({ severity: 'warn', summary: 'Внимание', detail: 'Файлы настроек не найдены в бакете', life: 3000 })
      settings.value = null
    }
  } catch (error) {
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить список файлов', life: 3000 })
  } finally {
    loadingFiles.value = false
  }
}

const loadSelectedConfig = async () => {
  if (!selectedFile.value) {
    console.warn('selectedFile is null, skipping load')
    return
  }
  try {
    console.log('Loading config for file:', selectedFile.value)
    const response = await settingsApi.getConfig(selectedFile.value)
    console.log('Response status:', response.status)
    console.log('Response data type:', typeof response.data)
    console.log('Response data preview:', response.data)

    let data = response.data

    // Если строка — парсим
    if (typeof data === 'string') {
      try {
        data = JSON.parse(data)
        console.log('Parsed JSON data:', data)
      } catch (parseError) {
        console.error('JSON parse error:', parseError)
        throw new Error('Неверный формат JSON')
      }
    }

    // Проверяем, что data — объект, но не массив и не null
    if (typeof data !== 'object' || data === null || Array.isArray(data)) {
      console.error('Data is not an object:', data)
      throw new Error('Данные не являются объектом')
    }

    console.log('Final data object:', data)
    settings.value = data
    originalSettings.value = JSON.parse(JSON.stringify(data))

    // Эти функции могут вызывать ошибки — обернём их
    try {
      updateStringArrays()
    } catch (e) {
      console.error('Error in updateStringArrays:', e)
    }
    try {
      updateJsonText()
    } catch (e) {
      console.error('Error in updateJsonText:', e)
    }

    toast.add({ severity: 'success', summary: 'Успешно', detail: `Загружен файл: ${selectedFile.value}`, life: 3000 })
  } catch (error) {
    console.error('Error in loadSelectedConfig:', error)
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось загрузить настройки: ' + error.message, life: 3000 })
    settings.value = null
  }
}

// --- Сохранение и сброс ---
const saveAll = async () => {
  if (!selectedFile.value) {
    toast.add({ severity: 'warn', summary: 'Ошибка', detail: 'Не выбран файл для сохранения', life: 3000 })
    return
  }
  try {
    updateJsonText()
    console.log('Saving with file name:', selectedFile.value)
    await settingsApi.saveConfig(settings.value, selectedFile.value)
    toast.add({ severity: 'success', summary: 'Успешно', detail: `Настройки сохранены в ${selectedFile.value}`, life: 3000 })
    originalSettings.value = JSON.parse(JSON.stringify(settings.value))
    await loadFileList()
  } catch (error) {
    toast.add({ severity: 'error', summary: 'Ошибка', detail: 'Не удалось сохранить настройки', life: 3000 })
  }
}

const resetChanges = () => {
  if (confirm('Отменить все изменения?')) {
    settings.value = JSON.parse(JSON.stringify(originalSettings.value))
    updateStringArrays()
    updateJsonText()
  }
}

// Инициализация
onMounted(() => {
  loadFileList()
})
</script>

<style scoped>
.settings-page {
  padding: 20px;
}
.page-title {
  margin-bottom: 20px;
}
.file-selector {
  background: var(--surface-card);
  padding: 15px 20px;
  border-radius: 6px;
  margin-bottom: 20px;
  border: 1px solid var(--surface-border);
}
.file-selector-row {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}
.file-label {
  font-weight: 600;
  margin-right: 5px;
}
.file-dropdown {
  flex: 0 0 350px;
}
.file-info {
  margin-top: 8px;
  font-size: 0.9rem;
  color: var(--text-color-secondary);
}
.table-toolbar {
  margin-bottom: 15px;
}
.field {
  margin-bottom: 15px;
}
.field label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}
.required {
  color: red;
}
.w-full {
  width: 100%;
}
.action-buttons {
  margin-top: 30px;
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  border-top: 1px solid var(--surface-border);
  padding-top: 20px;
}
.text-green {
  color: var(--green-500);
}
.text-red {
  color: var(--red-500);
}
.loading {
  text-align: center;
  padding: 50px;
  font-size: 1.2rem;
}
</style>