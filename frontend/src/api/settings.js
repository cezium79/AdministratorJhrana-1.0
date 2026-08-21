import http from './http'

export const settingsApi = {
  // Получить список устройств (массив объектов { id, name })
  listDevices() {
    return http.get('/settings/devices')
  },
  // Загрузить конфиг для устройства
  getConfig(deviceId) {
    return http.get(`/settings/config?deviceId=${encodeURIComponent(deviceId)}`)
  },
  // Сохранить конфиг для устройства с указанным именем файла
  saveConfig(deviceId, fileName, data) {
    return http.post(`/settings/config?deviceId=${encodeURIComponent(deviceId)}&fileName=${encodeURIComponent(fileName)}`, data, {
      headers: { 'Content-Type': 'application/json' }
    })
  },
  // Получить map { deviceId: name }
  getDeviceNames() {
    return http.get('/settings/device-names')
  },
  // Сохранить map с именами устройств
  saveDeviceNames(namesMap) {
    return http.post('/settings/device-names', namesMap, {
      headers: { 'Content-Type': 'application/json' }
    })
  }
}