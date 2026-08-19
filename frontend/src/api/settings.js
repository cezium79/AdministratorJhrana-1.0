import http from './http'

export const settingsApi = {
  getConfig(fileName) {
    const url = fileName ? `/settings/config?file=${encodeURIComponent(fileName)}` : '/settings/config'
    return http.get(url)
  },
  saveConfig(data, fileName) {
    const url = fileName ? `/settings/config?file=${encodeURIComponent(fileName)}` : '/settings/config'
    return http.post(url, data, {
      headers: { 'Content-Type': 'application/json' }
    })
  },
  listConfigFiles() {
    return http.get('/settings/list')
  }
}