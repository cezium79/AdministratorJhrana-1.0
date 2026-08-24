
// === Импорт стилей PrimeVue и PrimeIcons из node_modules ===
/*import 'primevue/resources/themes/lara-light-blue/theme.css'
import 'primevue/resources/primevue.css'
import 'primeicons/primeicons.css'*/
import './style.css'
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'




// PrimeVue 3.x
import Calendar from 'primevue/calendar'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'

import TabView from 'primevue/tabview'
import TabPanel from 'primevue/tabpanel'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Dropdown from 'primevue/dropdown'
import Checkbox from 'primevue/checkbox'
import MultiSelect from 'primevue/multiselect'
import InputNumber from 'primevue/inputnumber'
import Toast from 'primevue/toast'

const app = createApp(App)

app.use(PrimeVue)
app.use(ToastService)
app.use(router)
app.use(createPinia())

app.component('TabView', TabView)
app.component('TabPanel', TabPanel)
app.component('DataTable', DataTable)
app.component('Column', Column)
app.component('Button', Button)
app.component('Dialog', Dialog)
app.component('InputText', InputText)
app.component('Textarea', Textarea)
app.component('Dropdown', Dropdown)
app.component('Checkbox', Checkbox)
app.component('MultiSelect', MultiSelect)
app.component('InputNumber', InputNumber)
app.component('Toast', Toast)
app.component('Calendar', Calendar)

app.mount('#app')