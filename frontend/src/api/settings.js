import http from './http'

export const settingsApi = {
  // Получить список устройств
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
  }
}